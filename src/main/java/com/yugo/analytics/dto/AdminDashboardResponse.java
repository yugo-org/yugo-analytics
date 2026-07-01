package com.yugo.analytics.dto;
import com.yugo.analytics.dto.auth.AuthUserDTO;
import com.yugo.analytics.dto.trip.TripDTO;
import com.yugo.common.dto.wallet.WalletDTO;
import com.yugo.common.dto.route.RouteResponse;
import com.yugo.common.dto.token.TokenDTO;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
@Builder
public class AdminDashboardResponse {
    private List<AuthUserDTO> users;
    private Page<TripDTO> trips;
    private List<WalletDTO> wallets;
    private List<TokenDTO> tokens;
    private List<RouteResponse> routes;
}
