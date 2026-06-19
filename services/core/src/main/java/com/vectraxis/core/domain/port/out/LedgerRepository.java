package com.vectraxis.core.domain.port.out;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public interface LedgerRepository {

    void appendEntry(UUID walletId, UUID transactionId, String entryType,
                     BigDecimal amount, BigDecimal balanceAfter, String description);

    BigDecimal sumDebitsSince(UUID walletId, Instant since);
}
