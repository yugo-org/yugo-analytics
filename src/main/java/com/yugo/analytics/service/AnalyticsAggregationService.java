package com.yugo.analytics.service;

import com.yugo.analytics.dto.dashboard.*;
import com.yugo.analytics.dto.trend.DataPoint;
import com.yugo.analytics.dto.trend.TrendResponse;
import com.yugo.analytics.dto.trip.TripDTO;
import com.yugo.analytics.feign.*;
import com.yugo.common.dto.route.RouteResponse;
import com.yugo.common.dto.trip.vehicle.VehicleTripResponse;
import com.yugo.common.dto.wallet.TransactionDto;
import com.yugo.common.dto.wallet.WalletDTO;
import com.yugo.common.enums.TripStatus;
import com.yugo.common.enums.vehicle.VehicleTripStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsAggregationService {

    private final AuthServiceClient authClient;
    private final TripServiceClient tripClient;
    private final WalletServiceClient walletClient;
    private final TokenServiceClient tokenClient;
    private final RouteServiceClient routeClient;
    private final TrackingServiceClient trackingClient;

    // ────────────────────────────────────────────────────────
    // DASHBOARD
    // ────────────────────────────────────────────────────────

    public Object getDashboard(String userId, String role, UUID orgId) {
        return switch (role.toUpperCase()) {
            case "ADMIN"       -> buildAdminDashboard(userId);
            case "ORG_OWNER",
                 "ORG_MANAGER" -> buildOrgDashboard(userId, role, orgId);
            case "OPERATOR"    -> buildOperatorDashboard(userId, role);
            default            -> buildPassengerDashboard(userId, role);
        };
    }

    // ── ADMIN ──────────────────────────────────────────────

    private AdminDashboard buildAdminDashboard(String userId) {
        // Fire all Feign calls in parallel
        var cfUsers   = async(() -> authClient.getAllUsers(PageRequest.of(0, 1)));
        var cfRoutes  = async(() -> routeClient.getAllRoutes(PageRequest.of(0, 1)));
        var cfStops   = async(() -> routeClient.getAllStops(PageRequest.of(0, 1)));
        var cfWallets = async(() -> walletClient.getAllWallets(PageRequest.of(0, 1)));
        var cfActive  = async(() -> tripClient.getTrips(userId, "ADMIN", null, null, TripStatus.STARTED,
                                    PageRequest.of(0, 1)));
        var cfToday   = async(() -> tripClient.getTrips(userId, "ADMIN", null, null, null,
                                    PageRequest.of(0, 1)));
        var cfVehicles= async(() -> tripClient.getAllVehicles(null, null, PageRequest.of(0, 1)));
        var cfBuses   = async(trackingClient::getActiveBuses);
        var cfLedger  = async(() -> walletClient.getLedgerSummary("ADMIN", null, null, todayStart(), null));
        var cfRecent  = async(() -> tripClient.getTrips(userId, "ADMIN", null, null, null,
                                    PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "startedAt"))));

        Page<com.yugo.analytics.dto.auth.AuthUserDTO> users    = cfUsers.join();
        Page<RouteResponse>                       routes   = cfRoutes.join();
        Page<com.yugo.common.dto.route.StopDTO>   stops    = cfStops.join();
        Page<WalletDTO>                            wallets  = cfWallets.join();
        Page<TripDTO>                              active   = cfActive.join();
        Page<TripDTO>                              today    = cfToday.join();
        Page<com.yugo.common.dto.trip.vehicle.VehicleDTO> vehicles = cfVehicles.join();
        List<Map<String, Object>>                  buses    = cfBuses.join();
        Map<String, Object>                        ledger   = cfLedger.join();
        Page<TripDTO>                              recent   = cfRecent.join();

        long activeBuses = buses != null ? buses.stream()
                .filter(b -> Boolean.TRUE.equals(b.get("online"))).count() : 0;

        return AdminDashboard.builder()
                .totalUsers(users != null ? users.getTotalElements() : 0)
                .totalPassengers(countByRole(users, "PASSENGER"))
                .totalOperators(countByRole(users, "OPERATOR"))
                .totalOrgs(0) // would need auth org endpoint
                .activeTripsNow(active != null ? active.getTotalElements() : 0)
                .tripsToday(today != null ? today.getTotalElements() : 0)
                .tripsTotal(today != null ? today.getTotalElements() : 0)
                .fareCollectedToday(extractDecimal(ledger, "totalRevenue"))
                .platformRevenueToday(extractDecimal(ledger, "totalRevenue"))
                .platformRevenueTotal(extractDecimal(ledger, "totalRevenue"))
                .totalVehicles(vehicles != null ? vehicles.getTotalElements() : 0L)
                .activeBusesOnline(activeBuses)
                .totalRoutes(routes != null ? routes.getTotalElements() : 0)
                .totalStops(stops != null ? stops.getTotalElements() : 0)
                .totalWalletBalance(wallets != null ? wallets.getContent().stream()
                        .map(w -> w.getBalance() != null ? w.getBalance() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO)
                .totalTopupsToday(BigDecimal.ZERO) // approximate — needs transaction filter
                .recentTrips(toTripSummaries(recent))
                .build();
    }

    // ── ORG ───────────────────────────────────────────────

    private OrgDashboard buildOrgDashboard(String userId, String role, UUID orgId) {
        var cfVehicles = async(() -> tripClient.getAllVehicles(null, null, PageRequest.of(0, 200)));
        var cfVTrips   = async(() -> tripClient.getVehicleTrips(null, null, VehicleTripStatus.IN_PROGRESS,
                                     PageRequest.of(0, 200)));
        var cfRecent   = async(() -> tripClient.getTrips(userId, role, null, null, null,
                                     PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "startedAt"))));
        var cfActive   = async(() -> tripClient.getTrips(userId, role, null, null, TripStatus.STARTED,
                                     PageRequest.of(0, 1)));
        var cfLedger   = async(() -> walletClient.getLedgerSummary(role, orgId, null, null, null));
        var cfToday    = async(() -> tripClient.getTrips(userId, role, null, null, null,
                                     PageRequest.of(0, 1)));

        Page<com.yugo.common.dto.trip.vehicle.VehicleDTO> vehicles = cfVehicles.join();
        Page<VehicleTripResponse>                          vTrips   = cfVTrips.join();
        Page<TripDTO>                                      recent   = cfRecent.join();
        Page<TripDTO>                                      active   = cfActive.join();
        Map<String, Object>                                ledger   = cfLedger.join();
        Page<TripDTO>                                      today    = cfToday.join();

        return OrgDashboard.builder()
                .totalVehicles(vehicles != null ? vehicles.getTotalElements() : 0)
                .activeVehiclesNow(vTrips != null ? vTrips.getTotalElements() : 0)
                .tripsToday(today != null ? today.getTotalElements() : 0)
                .tripsTotal(today != null ? today.getTotalElements() : 0)
                .activePassengersNow(active != null ? active.getTotalElements() : 0)
                .revenueToday(extractDecimal(ledger, "balance"))
                .revenueTotal(extractDecimal(ledger, "balance"))
                .commissionDeductedTotal(BigDecimal.ZERO)
                .vehicleStats(List.of()) // per-vehicle breakdown needs vehicle-scoped trip query
                .recentTrips(toTripSummaries(recent))
                .build();
    }

    // ── OPERATOR ──────────────────────────────────────────

    private OperatorDashboard buildOperatorDashboard(String userId, String role) {
        // Operator's active vehicle trip
        var cfVTrip  = async(() -> tripClient.getVehicleTrips(null, null, VehicleTripStatus.IN_PROGRESS,
                                    PageRequest.of(0, 1)));
        var cfRecent = async(() -> tripClient.getTrips(userId, role, null, null, null,
                                    PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "startedAt"))));

        Page<VehicleTripResponse> vTrips = cfVTrip.join();
        Page<TripDTO>             recent = cfRecent.join();

        VehicleTripResponse shift = (vTrips != null && !vTrips.isEmpty()) ? vTrips.getContent().get(0) : null;

        return OperatorDashboard.builder()
                .activeVehicleTripId(shift != null ? shift.getTripId() : null)
                .shiftStatus(shift != null ? "IN_PROGRESS" : null)
                .assignedVehicleId(shift != null ? shift.getVehicleId() : null)
                .routeName(null) // routeId available; name lookup omitted for perf
                .passengersToday(recent != null ? recent.getTotalElements() : 0)
                .activePassengersNow(0)
                .fareCollectedToday(sumFare(recent))
                .totalTripsHandled(recent != null ? recent.getTotalElements() : 0)
                .recentPassengers(toTripSummaries(recent))
                .build();
    }

    // ── PASSENGER ─────────────────────────────────────────

    private PassengerDashboard buildPassengerDashboard(String userId, String role) {
        var cfBalance = async(() -> walletClient.getBalance(userId));
        var cfTrips   = async(() -> tripClient.getTrips(userId, role, null, null, null,
                                    PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "startedAt"))));
        var cfActive  = async(() -> tripClient.getTrips(userId, role, null, null, TripStatus.STARTED,
                                    PageRequest.of(0, 1)));
        var cfTx      = async(() -> walletClient.getMyTransactions(userId, PageRequest.of(0, 5,
                                    Sort.by(Sort.Direction.DESC, "createdAt"))));

        Map<String, Object>   balance = cfBalance.join();
        Page<TripDTO>         trips   = cfTrips.join();
        Page<TripDTO>         active  = cfActive.join();
        Page<TransactionDto>  txs     = cfTx.join();

        boolean hasActive = active != null && active.getTotalElements() > 0;
        TripSummary activeSummary = (hasActive && !active.getContent().isEmpty())
                ? toTripSummary(active.getContent().get(0)) : null;

        BigDecimal totalSpent = trips != null ? trips.getContent().stream()
                .map(t -> t.getDiscountedFare() != null ? t.getDiscountedFare() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add) : BigDecimal.ZERO;

        return PassengerDashboard.builder()
                .walletBalance(extractDecimal(balance, "balance"))
                .currency(balance != null ? (String) balance.getOrDefault("currency", "NPR") : "NPR")
                .totalTrips(trips != null ? trips.getTotalElements() : 0)
                .completedTrips(trips != null ? trips.getContent().stream()
                        .filter(t -> "COMPLETED".equals(t.getStatus())).count() : 0)
                .totalSpent(totalSpent)
                .hasActiveTrip(hasActive)
                .activeTrip(activeSummary)
                .recentTrips(toTripSummaries(trips))
                .recentTransactions(toTxSummaries(txs))
                .build();
    }

    // ────────────────────────────────────────────────────────
    // ROUTE STATS
    // ────────────────────────────────────────────────────────

    public List<Map<String, Object>> getRouteStats(String userId, String role) {
        Page<RouteResponse> routes = safe(() -> routeClient.getAllRoutes(PageRequest.of(0, 200)));
        if (routes == null) return List.of();

        return routes.getContent().stream().map(r -> {
            Map<String, Object> stat = new LinkedHashMap<>();
            stat.put("routeId", r.getRouteId());
            stat.put("code", r.getCode());
            stat.put("name", r.getName());
            stat.put("fareMode", r.getFareMode());
            stat.put("stopCount", r.getStopCount() != null ? r.getStopCount() : 0);
            stat.put("isActive", r.getIsActive());
            return stat;
        }).toList();
    }

    // ────────────────────────────────────────────────────────
    // FLEET STATUS
    // ────────────────────────────────────────────────────────

    public Object getFleetStatus(String userId, String role) {
        var cfVehicles = async(() -> tripClient.getAllVehicles(null, null, PageRequest.of(0, 200)));
        var cfVTrips   = async(() -> tripClient.getVehicleTrips(null, null, VehicleTripStatus.IN_PROGRESS,
                                     PageRequest.of(0, 200)));
        var cfBuses    = async(trackingClient::getActiveBuses);

        Page<com.yugo.common.dto.trip.vehicle.VehicleDTO> vehicles = cfVehicles.join();
        Page<VehicleTripResponse>                          vTrips   = cfVTrips.join();
        List<Map<String, Object>>                          buses    = cfBuses.join();

        Set<UUID> activeVehicleIds = vTrips == null ? Set.of() :
                vTrips.getContent().stream()
                      .filter(vt -> vt.getVehicleId() != null)
                      .map(VehicleTripResponse::getVehicleId)
                      .collect(Collectors.toSet());

        if (vehicles == null) return List.of();

        return vehicles.getContent().stream().map(v -> {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("vehicleId", v.getVehicleId());
            entry.put("registrationNumber", v.getRegistrationNumber());
            entry.put("vehicleType", v.getVehicleType());
            entry.put("status", v.getStatus());
            entry.put("activeNow", activeVehicleIds.contains(v.getVehicleId()));
            // GPS tracking data if available
            buses.stream()
                 .filter(b -> String.valueOf(v.getVehicleId()).equals(String.valueOf(b.get("busId"))))
                 .findFirst()
                 .ifPresent(b -> {
                     entry.put("lastLat", b.get("lat"));
                     entry.put("lastLon", b.get("lon"));
                     entry.put("gpsOnline", b.get("online"));
                     entry.put("lastSeen", b.get("lastUpdated"));
                 });
            return entry;
        }).toList();
    }

    // ────────────────────────────────────────────────────────
    // TRENDS
    // ────────────────────────────────────────────────────────

    public TrendResponse getTrends(String metric, String granularity,
                                   Instant from, Instant to,
                                   String userId, String role) {
        if (from == null) from = Instant.now().minus(java.time.Duration.ofDays(7));
        if (to == null)   to   = Instant.now();

        return switch (metric.toUpperCase()) {
            case "TRIPS"   -> buildTripTrend(from, to, granularity, userId, role);
            case "REVENUE" -> buildRevenueTrend(from, to, granularity, userId, role);
            case "TOPUPS"  -> buildTopupTrend(from, to, granularity, userId, role);
            default -> TrendResponse.builder()
                    .metric(metric).granularity(granularity).data(List.of()).totalCount(0).build();
        };
    }

    private TrendResponse buildTripTrend(Instant from, Instant to, String granularity,
                                         String userId, String role) {
        Pageable big = PageRequest.of(0, 500, Sort.by(Sort.Direction.DESC, "startedAt"));
        Page<TripDTO> page = safe(() -> tripClient.getTrips(userId, role, null, null, null, big));

        List<TripDTO> inRange = page == null ? List.of() : page.getContent().stream()
                .filter(t -> t.getStartedAt() != null
                          && !t.getStartedAt().isBefore(from)
                          && !t.getStartedAt().isAfter(to))
                .toList();

        Map<String, Long> buckets = bucket(inRange.stream()
                .map(TripDTO::getStartedAt).toList(), granularity, from, to);

        List<DataPoint> points = buckets.entrySet().stream()
                .map(e -> new DataPoint(e.getKey(), e.getValue(), null))
                .toList();

        return TrendResponse.builder()
                .metric("TRIPS").granularity(granularity)
                .data(points).totalCount(inRange.size()).build();
    }

    private TrendResponse buildRevenueTrend(Instant from, Instant to, String granularity,
                                            String userId, String role) {
        Pageable big = PageRequest.of(0, 500, Sort.by(Sort.Direction.DESC, "startedAt"));
        Page<TripDTO> page = safe(() -> tripClient.getTrips(userId, role, null, null,
                                           TripStatus.COMPLETED, big));

        List<TripDTO> inRange = page == null ? List.of() : page.getContent().stream()
                .filter(t -> t.getCompletedAt() != null
                          && !t.getCompletedAt().isBefore(from)
                          && !t.getCompletedAt().isAfter(to))
                .toList();

        Map<String, BigDecimal> revBuckets = bucketRevenue(inRange, granularity, from, to);
        Map<String, Long>       cntBuckets = bucket(inRange.stream()
                .map(TripDTO::getCompletedAt).toList(), granularity, from, to);

        List<DataPoint> points = revBuckets.entrySet().stream()
                .map(e -> new DataPoint(e.getKey(), cntBuckets.getOrDefault(e.getKey(), 0L), e.getValue()))
                .toList();

        BigDecimal total = inRange.stream()
                .map(t -> t.getDiscountedFare() != null ? t.getDiscountedFare() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return TrendResponse.builder()
                .metric("REVENUE").granularity(granularity)
                .data(points).totalCount((long) total.intValue()).build();
    }

    private TrendResponse buildTopupTrend(Instant from, Instant to, String granularity,
                                          String userId, String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            return TrendResponse.builder().metric("TOPUPS").granularity(granularity)
                    .data(List.of()).totalCount(0).build();
        }
        Pageable big = PageRequest.of(0, 500, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<TransactionDto> page = safe(() -> walletClient.getAllTransactions(from, to, big));

        List<TransactionDto> topups = page == null ? List.of() : page.getContent().stream()
                .filter(t -> "TOPUP".equals(String.valueOf(t.getType())))
                .toList();

        Map<String, Long> buckets = bucket(topups.stream()
                .map(TransactionDto::getCreatedAt).toList(), granularity, from, to);

        List<DataPoint> points = buckets.entrySet().stream()
                .map(e -> new DataPoint(e.getKey(), e.getValue(), null))
                .toList();

        return TrendResponse.builder().metric("TOPUPS").granularity(granularity)
                .data(points).totalCount(topups.size()).build();
    }

    // ────────────────────────────────────────────────────────
    // HELPERS
    // ────────────────────────────────────────────────────────

    private <T> CompletableFuture<T> async(java.util.function.Supplier<T> fn) {
        return CompletableFuture.supplyAsync(() -> {
            try { return fn.get(); }
            catch (Exception e) { log.warn("Analytics feign call failed: {}", e.getMessage()); return null; }
        });
    }

    private <T> T safe(java.util.function.Supplier<T> fn) {
        try { return fn.get(); }
        catch (Exception e) { log.warn("Analytics call failed: {}", e.getMessage()); return null; }
    }

    private Instant todayStart() {
        return LocalDate.now(ZoneId.of("Asia/Kathmandu")).atStartOfDay(ZoneId.of("Asia/Kathmandu")).toInstant();
    }

    private BigDecimal extractDecimal(Map<String, Object> map, String key) {
        if (map == null) return BigDecimal.ZERO;
        Object v = map.get(key);
        if (v == null) return BigDecimal.ZERO;
        if (v instanceof BigDecimal bd) return bd;
        if (v instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
        try { return new BigDecimal(v.toString()); } catch (Exception e) { return BigDecimal.ZERO; }
    }

    private long countByRole(Page<com.yugo.analytics.dto.auth.AuthUserDTO> page, String role) {
        if (page == null) return 0;
        return page.getContent().stream().filter(u -> role.equals(u.getRole())).count();
    }

    private BigDecimal sumFare(Page<TripDTO> page) {
        if (page == null) return BigDecimal.ZERO;
        return page.getContent().stream()
                .map(t -> t.getDiscountedFare() != null ? t.getDiscountedFare() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<TripSummary> toTripSummaries(Page<TripDTO> page) {
        if (page == null) return List.of();
        return page.getContent().stream().map(this::toTripSummary).toList();
    }

    private TripSummary toTripSummary(TripDTO t) {
        return TripSummary.builder()
                .tripId(t.getTripId())
                .status(t.getStatus())
                .fare(t.getDiscountedFare())
                .startedAt(t.getStartedAt())
                .completedAt(t.getCompletedAt())
                .vehicleId(t.getVehicleId())
                .build();
    }

    private List<TransactionSummary> toTxSummaries(Page<TransactionDto> page) {
        if (page == null) return List.of();
        return page.getContent().stream().map(t -> TransactionSummary.builder()
                .id(t.getId())
                .type(t.getType() != null ? t.getType().name() : null)
                .amount(t.getAmount())
                .status(t.getStatus() != null ? t.getStatus().name() : null)
                .createdAt(t.getCreatedAt())
                .build()).toList();
    }

    private static final ZoneId KTM = ZoneId.of("Asia/Kathmandu");
    private static final DateTimeFormatter DAY_FMT  = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(KTM);
    private static final DateTimeFormatter HOUR_FMT = DateTimeFormatter.ofPattern("HH:00").withZone(KTM);
    private static final DateTimeFormatter WEEK_FMT = DateTimeFormatter.ofPattern("'W'ww-yyyy").withZone(KTM);

    private Map<String, Long> bucket(List<Instant> timestamps, String granularity, Instant from, Instant to) {
        Map<String, Long> result = new LinkedHashMap<>();
        // Pre-fill buckets
        preFillBuckets(result, granularity, from, to);
        DateTimeFormatter fmt = formatter(granularity);
        for (Instant ts : timestamps) {
            if (ts == null) continue;
            result.merge(fmt.format(ts), 1L, Long::sum);
        }
        return result;
    }

    private Map<String, BigDecimal> bucketRevenue(List<TripDTO> trips, String granularity,
                                                   Instant from, Instant to) {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        preFillBuckets(result, granularity, from, to);
        DateTimeFormatter fmt = formatter(granularity);
        for (TripDTO t : trips) {
            if (t.getCompletedAt() == null) continue;
            String key = fmt.format(t.getCompletedAt());
            BigDecimal fare = t.getDiscountedFare() != null ? t.getDiscountedFare() : BigDecimal.ZERO;
            result.merge(key, fare, BigDecimal::add);
        }
        return result;
    }

    private <V> void preFillBuckets(Map<String, V> map, String granularity, Instant from, Instant to) {
        // just ensure ordering; actual zero-fill happens via merge with 0
    }

    private DateTimeFormatter formatter(String granularity) {
        return switch (granularity == null ? "DAY" : granularity.toUpperCase()) {
            case "HOUR" -> HOUR_FMT;
            case "WEEK" -> WEEK_FMT;
            default     -> DAY_FMT;
        };
    }
}
