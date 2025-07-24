package com.yugo.admin.service;


import com.yugo.admin.dto.*;
import com.yugo.admin.dto.wallet.WalletDTO;
import com.yugo.admin.feign.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminAggregationService {
    private final AuthServiceClient authClient;
    private final TripServiceClient tripClient;
    private final WalletServiceClient walletClient;
    private final TokenServiceClient tokenClient;
    private final RouteServiceClient routeClient;

    public AdminDashboardResponse getDashboard() {
        Pageable pageable = PageRequest.of(0, 10);
        return AdminDashboardResponse.builder()
                .users(authClient.getAllUsers())
                .trips(tripClient.getAllTrips(pageable))
                .wallets((List<WalletDTO>) walletClient.getAllWallets())
                .tokens(tokenClient.getAllTokens().getBody())
                .routes(routeClient.getAllRoutes())
                .build();
    }
}
