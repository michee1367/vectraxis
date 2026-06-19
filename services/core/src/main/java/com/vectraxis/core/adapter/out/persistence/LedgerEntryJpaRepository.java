package com.vectraxis.core.adapter.out.persistence;

import com.vectraxis.core.adapter.out.persistence.entity.LedgerEntryEntity;
import com.vectraxis.core.adapter.out.persistence.entity.LedgerEntryId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public interface LedgerEntryJpaRepository extends JpaRepository<LedgerEntryEntity, LedgerEntryId> {

    @Query(value = """
            SELECT COALESCE(SUM(amount), 0)
            FROM wallets.ledger_entries
            WHERE wallet_id = :walletId
              AND entry_type = 'DEBIT'
              AND created_at >= :since
            """, nativeQuery = true)
    BigDecimal sumDebitsSince(@Param("walletId") UUID walletId, @Param("since") Instant since);
}
