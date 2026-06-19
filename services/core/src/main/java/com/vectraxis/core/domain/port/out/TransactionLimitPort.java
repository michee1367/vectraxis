package com.vectraxis.core.domain.port.out;

import com.vectraxis.core.domain.model.Wallet;

import java.math.BigDecimal;
import java.util.UUID;

public interface TransactionLimitPort {

    void validateDebitWithinLimits(Wallet core, UUID transactionId, BigDecimal amount);
}
