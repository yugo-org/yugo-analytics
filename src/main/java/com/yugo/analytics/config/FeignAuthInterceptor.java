package com.yugo.analytics.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignAuthInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return;

        if (auth.getCredentials() instanceof String token) {
            template.header("Authorization", "Bearer " + token);
        }

        if (auth.getPrincipal() instanceof String userId) {
            template.header("X-User-Id", userId);
        }

        auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .findFirst()
                .ifPresent(role -> template.header("X-User-Role", role.substring(5)));

        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            // When gateway-authenticated (credentials=null), forward the original Bearer token
            // so downstream services (trip, wallet, etc.) can validate the user's JWT directly
            if (auth.getCredentials() == null) {
                String authHeader = attrs.getRequest().getHeader("Authorization");
                if (authHeader != null) template.header("Authorization", authHeader);
            }
            String orgId = attrs.getRequest().getHeader("X-Org-ID");
            if (orgId != null) template.header("X-Org-ID", orgId);
        }
    }
}
