package com.yugo.admin.dto.token;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;
@Data
public class ProvisionTokenCreateRequest {
    private String description;

    // The adminId is the ID of the user creating the token, not the device
    @NotNull
    private UUID adminId;

    private Instant expiresAt;
}