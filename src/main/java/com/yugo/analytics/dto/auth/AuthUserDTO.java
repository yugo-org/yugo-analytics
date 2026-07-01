package com.yugo.analytics.dto.auth;

import com.yugo.analytics.enums.UserVerificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthUserDTO {
    private UUID id;
    private String fullName;
    private String phone;
    private String role;
    private String userType;
    private UserVerificationStatus userVerificationStatus;
    private boolean isActive;
}