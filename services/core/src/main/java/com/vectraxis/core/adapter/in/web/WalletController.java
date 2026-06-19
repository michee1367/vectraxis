package com.vectraxis.core.adapter.in.web;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vectraxis.common.security.SecurityUtils;
import com.vectraxis.core.application.service.BalanceService;
import com.vectraxis.core.domain.model.Balance;
import com.vectraxis.core.domain.model.Wallet;
import com.vectraxis.core.domain.port.in.WalletUseCase;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@RestController
@RequestMapping("/api/v1/wallets")
@Tag(name = "wallets", description = "Gestion des wallets multi-devises")
public class WalletController {

    private final WalletUseCase walletUseCase;
    private final BalanceService balanceService;

    public WalletController(WalletUseCase walletUseCase, BalanceService balanceService) {
        this.walletUseCase = walletUseCase;
        this.balanceService = balanceService;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Créer un wallet")
    public ResponseEntity<WalletResponse> createWallet(@Valid @RequestBody CreateWalletRequest request) {
        UUID userId = SecurityUtils.getCurrentUserId();
        Wallet wallet = walletUseCase.createWallet(new WalletUseCase.CreateWalletCommand(
                userId, request.currency(), request.type(), request.label()));
        return ResponseEntity.status(HttpStatus.CREATED).body(WalletResponse.from(wallet));
    }

    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<WalletResponse> listwallets() {
        UUID userId = SecurityUtils.getCurrentUserId();
        return walletUseCase.listWallets(userId).stream()
                .map(WalletResponse::from)
                .toList();
    }

    @GetMapping("/{walletId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public WalletResponse getWallet(@PathVariable UUID walletId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        return WalletResponse.from(walletUseCase.getWallet(walletId, userId));
    }

    @GetMapping("/{walletId}/balance")
    @PreAuthorize("hasRole('CUSTOMER')")
    public BalanceResponse getBalance(@PathVariable UUID walletId) {
        UUID userId = SecurityUtils.getCurrentUserId();
        Balance balance = balanceService.getBalance(walletId, userId);
        return BalanceResponse.from(balance);
    }

    public record CreateWalletRequest(
            @NotBlank @Pattern(regexp = "^[A-Z]{3}$") String currency,
            Wallet.WalletType type,
            @Size(max = 100) String label
    ) {}

    public record WalletResponse(
            UUID walletId,
            String accountNumber,
            String currency,
            String type,
            String label,
            String status,
            int kycLevel,
            String dailyLimit,
            String monthlyLimit
    ) {
        static WalletResponse from(Wallet w) {
            return new WalletResponse(w.id(), maskAccountNumber(w.accountNumber()),
                    w.currency(), w.type().name(), w.label(), w.status().name(),
                    w.kycLevel(), w.dailyLimit().toPlainString(), w.monthlyLimit().toPlainString());
        }

        private static String maskAccountNumber(String accountNumber) {
            if (accountNumber.length() <= 4) return accountNumber;
            return accountNumber.substring(0, 3) + "****" + accountNumber.substring(accountNumber.length() - 4);
        }
    }

    public record BalanceResponse(
            UUID walletId,
            String balance,
            String availableBalance,
            String pendingBalance
    ) {
        static BalanceResponse from(Balance b) {
            return new BalanceResponse(b.walletId(), b.balance().toPlainString(),
                    b.availableBalance().toPlainString(), b.pendingBalance().toPlainString());
        }
    }
}
