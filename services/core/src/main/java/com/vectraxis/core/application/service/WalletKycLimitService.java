package com.vectraxis.core.application.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vectraxis.core.domain.model.Wallet;
import com.vectraxis.core.domain.port.in.WalletKycUseCase;
import com.vectraxis.core.domain.port.out.WalletEventPublisher;
import com.vectraxis.core.domain.port.out.WalletRepository;

@Service
@Transactional
public class WalletKycLimitService implements WalletKycUseCase {

    private static final Logger log = LoggerFactory.getLogger(WalletKycLimitService.class);

    private final WalletRepository coreRepository;
    private final WalletEventPublisher eventPublisher;

    public WalletKycLimitService(WalletRepository coreRepository,
                                 WalletEventPublisher eventPublisher) {
        this.coreRepository = coreRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public List<Wallet> applyKycLimits(UUID userId, int kycLevel) {
        List<Wallet> updated = new ArrayList<>();
        for (Wallet wallet : coreRepository.findByUserId(userId)) {
            if (wallet.status() == Wallet.WalletStatus.CLOSED) {
                continue;
            }
            if (wallet.kycLevel() == kycLevel
                    && wallet.dailyLimit().equals(wallet.applyKycLevel(kycLevel).dailyLimit())) {
                continue;
            }
            int previousLevel = wallet.kycLevel();
            Wallet withLimits = wallet.applyKycLevel(kycLevel);
            Wallet saved = coreRepository.save(withLimits);
            eventPublisher.publishLimitsUpdated(saved, previousLevel);
            updated.add(saved);
            log.info("Applied KYC level {} limits to Wallet {} (user {})", kycLevel, saved.id(), userId);
        }
        return updated;
    }
}
