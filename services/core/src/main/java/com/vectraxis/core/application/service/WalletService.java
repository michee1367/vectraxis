package com.vectraxis.core.application.service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vectraxis.core.domain.model.Balance;
import com.vectraxis.core.domain.model.Wallet;
import com.vectraxis.core.domain.model.WalletKycLimits;
import com.vectraxis.core.domain.port.in.WalletUseCase;
import com.vectraxis.core.domain.port.out.BalanceRepository;
import com.vectraxis.core.domain.port.out.WalletEventPublisher;
import com.vectraxis.core.domain.port.out.WalletRepository;

@Service
@Transactional
public class WalletService implements WalletUseCase {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final WalletRepository coreRepository;
    private final BalanceRepository balanceRepository;
    private final WalletEventPublisher eventPublisher;

    public WalletService(WalletRepository coreRepository,
                         BalanceRepository balanceRepository,
                         WalletEventPublisher eventPublisher) {
        this.coreRepository = coreRepository;
        this.balanceRepository = balanceRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Wallet createWallet(CreateWalletCommand command) {
        if (coreRepository.existsByUserIdAndCurrency(command.userId(), command.currency())) {
            throw new DuplicateWalletException(command.userId(), command.currency());
        }

        WalletKycLimits limits = WalletKycLimits.forLevel(0);
        Wallet core = new Wallet(
                UUID.randomUUID(),
                command.userId(),
                generateAccountNumber(),
                command.currency().toUpperCase(),
                command.type(),
                command.label(),
                Wallet.WalletStatus.ACTIVE,
                0,
                limits.dailyLimit(),
                limits.monthlyLimit(),
                Instant.now(),
                0L
        );

        core = coreRepository.save(core);

        Balance initialBalance = new Balance(core.id(), BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, null, 0L);
        balanceRepository.save(initialBalance);

        eventPublisher.publishWalletCreated(core);
        return core;
    }

    @Override
    @Transactional(readOnly = true)
    public Wallet getWallet(UUID walletId, UUID userId) {
        return coreRepository.findByIdAndUserId(walletId, userId)
                .orElseThrow(() -> new BalanceService.WalletNotFoundException(walletId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Wallet> listWallets(UUID userId) {
        return coreRepository.findByUserId(userId);
    }

    private String generateAccountNumber() {
        return "VS-" + String.format("%010d", Math.abs(RANDOM.nextLong()) % 10_000_000_000L);
    }

    public static class DuplicateWalletException extends RuntimeException {
        public DuplicateWalletException(UUID userId, String currency) {
            super("core already exists for user %s in currency %s".formatted(userId, currency));
        }
    }
}
