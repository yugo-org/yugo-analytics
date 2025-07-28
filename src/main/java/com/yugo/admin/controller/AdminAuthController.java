package com.yugo.admin.controller;

import com.yugo.admin.dto.auth.AuthUserDTO;
import com.yugo.admin.dto.auth.DocumentVerificationRequest;
import com.yugo.admin.dto.auth.DocumentVerificationResponse;
import com.yugo.admin.feign.AuthServiceClient;
import com.yugo.common.dto.auth.verification.VerificationRequestDto;
import com.yugo.common.dto.auth.verification.VerificationReviewDto;
import com.yugo.common.dto.auth.verification.VerificationReviewResponse;
import com.yugo.common.enums.Role;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AuthServiceClient authServiceClient;

    @GetMapping("/users")
    @Operation(
            summary = "Fetch All Users",
            description = "This endpoint retrieves all users from the authentication service. It is intended for administrative purposes only."

    )
    public List<AuthUserDTO> getAllUsers() {
        return authServiceClient.getAllUsers();
    }

    @GetMapping("/users/{userId}")
    @Operation(
            summary = "Fetch User by ID",
            description = "This endpoint retrieves a user by their ID from the authentication service. It is intended for administrative purposes only."
    )
    public AuthUserDTO getUserById(@PathVariable("userId") UUID userId) {
        return authServiceClient.getUserById(userId);
    }

    @PatchMapping("{userId}/active")
    @Operation(
            summary = "Change User Active Status",
            description = "This endpoint activates a user by their ID. It is intended for administrative purposes only."
    )
    public void changeUserActiveStatus(@PathVariable("userId") String userId, boolean active) {
        authServiceClient.changeUserActiveStatus(userId, active);
    }

    @PatchMapping("{userId}/role")
    @Operation(
            summary = "Change User Role",
            description = "This endpoint changes the role of a user by their ID. It is intended for administrative purposes only."
    )
    public AuthUserDTO changeUserRole(
            @PathVariable("userId") UUID userId,
            @RequestParam("role") Role role
    ) {
        return authServiceClient.changeUserRole(userId, role);
    }

    @PostMapping("verification/{requestId}/review")
    @Operation(
            summary = "Review Verification Request",
            description = "This endpoint allows an admin to review a verification request by its ID. It is intended for administrative purposes only."
    )
    VerificationReviewResponse reviewVerificationRequest(
            @PathVariable UUID requestId,
            @RequestBody VerificationReviewDto review
    ){
        return authServiceClient.reviewVerificationRequest(requestId, review);
    }

    @GetMapping("verification/requests")
    @Operation(
            summary = "Get All Verification Requests",
            description = "This endpoint retrieves all verification requests. It is intended for administrative purposes only."
    )
    List<VerificationRequestDto> getAllVerificationRequests(){
        return authServiceClient.getAllVerificationRequests();
    }




}
