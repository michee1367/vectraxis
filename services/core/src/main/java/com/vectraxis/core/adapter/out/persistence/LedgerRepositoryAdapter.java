package com.vectraxis.core.adapter.out.persistence;

import com.vectraxis.core.adapter.out.persistence.entity.LedgerEntryEntity;
import com.vectraxis.core.domain.port.out.LedgerRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Component
public class LedgerRepositoryAdapter implements LedgerRepository {

    private final LedgerEntryJpaRepository jpaRepository;

    public LedgerRepositoryAdapter(LedgerEntryJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void appendEntry(UUID walletId, UUID transactionId, String entryType,
                            BigDecimal amount, BigDecimal balanceAfter, String description) {
        LedgerEntryEntity entry = new LedgerEntryEntity();
        entry.setwalletId(walletId);
        entry.setTransactionId(transactionId);
        entry.setEntryType(entryType);
        entry.setAmount(amount);
        entry.setBalanceAfter(balanceAfter);
        entry.setDescription(description);
        jpaRepository.save(entry);
    }

    @Override
    public BigDecimal sumDebitsSince(UUID walletId, Instant since) {
        return jpaRepository.sumDebitsSince(walletId, since);
    }
}
