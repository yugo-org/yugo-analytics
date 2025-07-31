package com.yugo.admin.feign;

import com.yugo.admin.dto.auth.AuthUserDTO;
import com.yugo.admin.dto.auth.DocumentVerificationRequest;
import com.yugo.admin.dto.auth.DocumentVerificationResponse;
import com.yugo.admin.dto.auth.RegisterRequest;
import com.yugo.common.dto.auth.UserValidationResponse;
import com.yugo.common.dto.auth.verification.VerificationRequestDto;
import com.yugo.common.dto.auth.verification.VerificationReviewDto;
import com.yugo.common.dto.auth.verification.VerificationReviewResponse;
import com.yugo.common.enums.Role;
import com.yugo.common.enums.UserType;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "yugo-auth", url = "${services.auth}")
public interface AuthServiceClient {

    @GetMapping("/api/users/{userId}/validate")
    boolean validateUser(
            @PathVariable("userId") UUID userId,
            @RequestHeader("Authorization") String authorizationHeader
    );

    @GetMapping("/api/users/{userId}/type")
    UserType getUserType(
            @PathVariable("userId") UUID userId,
            @RequestHeader("Authorization") String token
    );

    @GetMapping("/api/auth/validate")
    UserValidationResponse validateToken(
            @RequestHeader("Authorization") String token,
            @RequestParam(name = "requiredRoles", required = false) List<Role> requiredRoles
    );

    @PostMapping("/api/verification/{requestId}/review")
    VerificationReviewResponse reviewVerificationRequest(
            @PathVariable UUID requestId,
            @RequestBody VerificationReviewDto review
    );

    @GetMapping("/api/verification/requests")
    List<VerificationRequestDto> getAllVerificationRequests();



    @GetMapping("/api/users")
    List<AuthUserDTO> getAllUsers();

    @PostMapping("/api/auth/register")
    AuthUserDTO registerUser(@RequestBody RegisterRequest request);

    @GetMapping("/api/users/{userId}")
    AuthUserDTO getUserById(@PathVariable UUID userId);

    @PatchMapping("/api/users/{userId}/active")
    ResponseEntity<Void> changeActiveStatus(@PathVariable UUID userId, @RequestParam boolean active);

    @PatchMapping("/api/users/{userId}/role")
    ResponseEntity<Void> changeUserRole(
            @PathVariable("userId") UUID userId,
            @RequestParam("role") Role role
    );

    @PostMapping("/api/users/document/verify")
    DocumentVerificationResponse verifyDocument(
            @RequestBody DocumentVerificationRequest request
    );


    @DeleteMapping("/api/users/{userId}")
    ResponseEntity<Void> deleteUser(@PathVariable UUID userId);


}
