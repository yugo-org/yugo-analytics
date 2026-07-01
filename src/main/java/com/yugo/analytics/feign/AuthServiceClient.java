package com.yugo.analytics.feign;

import com.yugo.analytics.dto.auth.AuthUserDTO;
import com.yugo.common.dto.auth.UserValidationResponse;
import com.yugo.common.dto.auth.verification.VerificationRequestDto;
import com.yugo.common.dto.auth.verification.VerificationReviewDto;
import com.yugo.common.dto.auth.verification.VerificationReviewResponse;
import com.yugo.common.enums.Role;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "yugo-auth", url = "${services.auth}")
public interface AuthServiceClient {

    @GetMapping("/api/v1/auth/validate")
    UserValidationResponse validateToken(
            @RequestHeader("Authorization") String token,
            @RequestParam(name = "requiredRoles", required = false) List<Role> requiredRoles
    );

    @GetMapping("/api/v1/users")
    Page<AuthUserDTO> getAllUsers(@PageableDefault(size = 200) Pageable pageable);

    @GetMapping("/api/v1/users/{userId}")
    AuthUserDTO getUserById(@PathVariable UUID userId);

    @PatchMapping("/api/v1/users/{userId}/active")
    ResponseEntity<Void> changeActiveStatus(@PathVariable UUID userId, @RequestParam boolean active);

    @PatchMapping("/api/v1/users/{userId}/role")
    ResponseEntity<Void> changeUserRole(@PathVariable UUID userId, @RequestParam Role role);

    @DeleteMapping("/api/v1/users/{userId}")
    ResponseEntity<Void> deleteUser(@PathVariable UUID userId);

    @GetMapping("/api/v1/verification/requests")
    List<VerificationRequestDto> getAllVerificationRequests();

    @PostMapping("/api/v1/verification/{requestId}/review")
    VerificationReviewResponse reviewVerificationRequest(
            @PathVariable UUID requestId,
            @RequestBody VerificationReviewDto review
    );
}
