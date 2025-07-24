package com.yugo.admin.dto.wallet;

import lombok.Data;
import java.util.UUID;

@Data
public class WalletDTO {
    private UUID userId;
    private double balance;
}
