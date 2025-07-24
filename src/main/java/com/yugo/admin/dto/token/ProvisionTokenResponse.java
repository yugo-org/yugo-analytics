package com.yugo.admin.dto.token;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class ProvisionTokenResponse {

    private UUID token;

    private String description;

    private UUID createdBy;

    private Instant createdAt;

    private Instant expiresAt;

    private boolean used;

    private Instant usedAt;

    private UUID assignedDeviceId;
}