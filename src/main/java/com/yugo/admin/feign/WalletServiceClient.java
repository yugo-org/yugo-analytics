package com.yugo.admin.feign;

import com.yugo.common.dto.wallet.TransactionDto;
import com.yugo.common.dto.wallet.WalletDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@FeignClient(name = "yugo-wallet", url = "${services.wallet}")
public interface WalletServiceClient {

    @GetMapping("/api/v1/wallets")
    Page<WalletDTO> getAllWallets(@PageableDefault(size = 1) Pageable pageable);

    @GetMapping("/api/v1/wallets/balance")
    Map<String, Object> getBalance(@RequestHeader("X-User-Id") String userId);

    @GetMapping("/api/v1/wallets/transactions")
    Page<TransactionDto> getAllTransactions(
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @PageableDefault(size = 200) Pageable pageable
    );

    @GetMapping("/api/v1/wallets/transactions/user")
    Page<TransactionDto> getMyTransactions(
            @RequestHeader("X-User-Id") String userId,
            @PageableDefault(size = 5) Pageable pageable
    );

    @GetMapping("/api/v1/ledger/summary")
    Map<String, Object> getLedgerSummary(
            @RequestHeader("X-User-Role") String role,
            @RequestHeader(value = "X-Org-ID", required = false) UUID orgId,
            @RequestHeader(value = "X-User-ID", required = false) UUID userId,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to
    );
}
