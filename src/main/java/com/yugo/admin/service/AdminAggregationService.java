package com.yugo.admin.service;

import com.yugo.admin.dto.AdminDashboardResponse;
import com.yugo.admin.feign.AuthServiceClient;
import com.yugo.admin.feign.RouteServiceClient;
import com.yugo.admin.feign.TokenServiceClient;
import com.yugo.admin.feign.TripServiceClient;
import com.yugo.admin.feign.WalletServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class AdminAggregationService {

    private final AuthServiceClient authClient;
    private final TripServiceClient tripClient;
    private final WalletServiceClient walletClient;
    private final TokenServiceClient tokenClient;
    private final RouteServiceClient routeClient;

    public AdminDashboardResponse getDashboard() {
        var users   = CompletableFuture.supplyAsync(authClient::getAllUsers);
        var trips   = CompletableFuture.supplyAsync(() -> tripClient.getAllTrips(PageRequest.of(0, 10)));
        var wallets = CompletableFuture.supplyAsync(() -> walletClient.getAllWallets().getBody());
        var tokens  = CompletableFuture.supplyAsync(() -> tokenClient.getAllTokens().getBody());
        var routes  = CompletableFuture.supplyAsync(routeClient::getAllRoutes);

        CompletableFuture.allOf(users, trips, wallets, tokens, routes).join();

        return AdminDashboardResponse.builder()
                .users(users.join())
                .trips(trips.join())
                .wallets(wallets.join())
                .tokens(tokens.join())
                .routes(routes.join())
                .build();
    }
}
