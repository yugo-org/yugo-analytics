package com.yugo.admin.security;

import com.yugo.admin.feign.AuthServiceClient;
import com.yugo.common.dto.auth.UserValidationResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final AuthServiceClient authServiceClient;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String forwardedUserId = request.getHeader("X-User-Id");
        String forwardedUserRole = request.getHeader("X-User-Role");
        if (forwardedUserId != null && forwardedUserRole != null) {
            setAuthentication(forwardedUserId, forwardedUserRole, null);
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            try {
                UserValidationResponse user = authServiceClient.validateToken(authHeader, Collections.emptyList());
                if (user.getRole() == null) {
                    response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User role missing");
                    return;
                }

                setAuthentication(user.getUserId().toString(), user.getRole(), authHeader.substring(7));
            } catch (Exception e) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void setAuthentication(String userId, String role, String credentials) {
        List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userId, credentials, authorities);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
