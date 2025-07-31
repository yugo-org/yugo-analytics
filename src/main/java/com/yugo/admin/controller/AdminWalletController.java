package com.yugo.admin.controller;

import com.yugo.admin.feign.WalletServiceClient;
import com.yugo.common.dto.wallet.LedgerEntryDTO;
import com.yugo.common.dto.wallet.TransactionDto;
import com.yugo.common.dto.wallet.WalletDTO;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/wallets")
@RequiredArgsConstructor
public class AdminWalletController {
    private final WalletServiceClient walletServiceClient;
    @GetMapping
    @Operation(
            summary = "Fetch All Wallets",
            description = "This endpoint retrieves all wallets from the wallet service. It is intended for administrative purposes only."
    )
    ResponseEntity<List<WalletDTO>> getAllWallets(){
        List<WalletDTO> walletDTOs = walletServiceClient.getAllWallets().getBody();
        return ResponseEntity.ok(walletDTOs);
    }

    @GetMapping("/transactions/user")
    @Operation(
            summary = "Fetch Transactions by User ID",
            description = "This endpoint retrieves all transactions for a specific user by their ID. It is intended for administrative purposes only."
    )
    ResponseEntity<List<TransactionDto>> getTransactionsByUserId(
            @RequestHeader("X-User-ID") UUID userId){
        return ResponseEntity.ok(
                walletServiceClient.getTransactionsByUserId(userId).getBody()
        );
    }

    @GetMapping("/transactions")
    @Operation(
            summary = "Fetch All Transactions",
            description = "This endpoint retrieves all transactions from the wallet service. It is intended for administrative purposes only."
    )
    ResponseEntity<List<TransactionDto>> getAllTransactions(){
        List<TransactionDto> transactions = walletServiceClient.getAllTransactions().getBody();
        if (transactions == null || transactions.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/ledgers")
    @Operation(
            summary = "Fetch All Ledger Entries",
            description = "This endpoint retrieves all ledger entries from the wallet service. It is intended for administrative purposes only."
    )
    ResponseEntity<List<LedgerEntryDTO>> getAllLedgerEntries(){
        List<LedgerEntryDTO> ledgerEntries = walletServiceClient.getAllLedgerEntries().getBody();
        return ResponseEntity.ok(ledgerEntries);
    }

}
