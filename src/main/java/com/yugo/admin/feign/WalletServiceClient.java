package com.yugo.admin.feign;

import com.yugo.common.dto.wallet.LedgerEntryDTO;
import com.yugo.common.dto.wallet.TransactionDto;
import com.yugo.common.dto.wallet.WalletDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "yugo-wallet", url = "${services.wallet}")
public interface WalletServiceClient {
    @GetMapping("/api/wallets")
    ResponseEntity<List<WalletDTO>> getAllWallets();

    @GetMapping("/api/wallets/transactions/user")
    ResponseEntity<List<TransactionDto>> getTransactionsByUserId(
            @RequestHeader("X-User-ID") UUID userId);

    @GetMapping("/api/wallets/transactions")
    ResponseEntity<List<TransactionDto>> getAllTransactions();

    @GetMapping("/api/wallets/ledgers")
    ResponseEntity<List<LedgerEntryDTO>> getAllLedgerEntries();


}
