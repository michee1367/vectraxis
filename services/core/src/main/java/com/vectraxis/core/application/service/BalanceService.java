package com.vectraxis.core.application.service;

import com.vectraxis.core.domain.model.Balance;
import com.vectraxis.core.domain.model.InsufficientFundsException;
import com.vectraxis.core.domain.model.Wallet;
import com.vectraxis.core.domain.port.in.BalanceUseCase;
import com.vectraxis.core.domain.port.out.BalanceRepository;
import com.vectraxis.core.domain.port.out.LedgerRepository;
import com.vectraxis.core.domain.port.out.TransactionLimitPort;
import com.vectraxis.core.domain.port.out.WalletEventPublisher;
import com.vectraxis.core.domain.port.out.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional
public class BalanceService implements BalanceUseCase {

    private final WalletRepository walletRepository;
    private final BalanceRepository balanceRepository;
    private final LedgerRepository ledgerRepository;
    private final TransactionLimitPort transactionLimitPort;
    private final WalletEventPublisher eventPublisher;

    public BalanceService(WalletRepository walletRepository,
                          BalanceRepository balanceRepository,
                          LedgerRepository ledgerRepository,
                          TransactionLimitPort transactionLimitPort,
                          WalletEventPublisher eventPublisher) {
        this.walletRepository = walletRepository;
        this.balanceRepository = balanceRepository;
        this.ledgerRepository = ledgerRepository;
        this.transactionLimitPort = transactionLimitPort;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional(readOnly = true)
    public Balance getBalance(UUID walletId, UUID userId) {
        walletRepository.findByIdAndUserId(walletId, userId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));
        return balanceRepository.findBywalletId(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));
    }

    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public Balance debit(UUID walletId, UUID transactionId, BigDecimal amount, String description) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));

        if (!wallet.isOperational()) {
            throw new WalletFrozenException(walletId);
        }

        transactionLimitPort.validateDebitWithinLimits(wallet, transactionId, amount);

        Balance balance = balanceRepository.findBywalletIdForUpdate(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));

        Balance updated;
        try {
            updated = balance.debit(amount);
        } catch (InsufficientFundsException e) {
            throw e;
        }

        balanceRepository.save(updated);
        ledgerRepository.appendEntry(walletId, transactionId, "DEBIT", amount,
                updated.balance(), description);
        eventPublisher.publishBalanceUpdated(walletId, updated);
        return updated;
    }

    @Override
    @Transactional(isolation = Isolation.REPEATABLE_READ)
    public Balance credit(UUID walletId, UUID transactionId, BigDecimal amount, String description) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));

        if (wallet.status() == Wallet.WalletStatus.CLOSED) {
            throw new WalletClosedException(walletId);
        }

        Balance balance = balanceRepository.findBywalletIdForUpdate(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));

        Balance updated = balance.credit(amount);
        balanceRepository.save(updated);
        ledgerRepository.appendEntry(walletId, transactionId, "CREDIT", amount,
                updated.balance(), description);
        eventPublisher.publishBalanceUpdated(walletId, updated);
        return updated;
    }

    public static class WalletNotFoundException extends RuntimeException {
        public WalletNotFoundException(UUID walletId) {
            super("wallet not found: " + walletId);
        }
    }

    public static class WalletFrozenException extends RuntimeException {
        public WalletFrozenException(UUID walletId) {
            super("wallet is frozen: " + walletId);
        }
    }

    public static class WalletClosedException extends RuntimeException {
        public WalletClosedException(UUID walletId) {
            super("wallet is closed: " + walletId);
        }
    }
}
