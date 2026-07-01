package com.yugo.analytics.dto.auth;


import lombok.Data;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Data
public class DocumentVerificationRequest {

    @NotNull
    private UUID documentId;

    @NotNull
    private UUID userId;

    @NotNull
    private Boolean approved;

    @NotNull
    private UUID reviewerId; // UUID of the analytics or reviewer

    private String remarks;
}
