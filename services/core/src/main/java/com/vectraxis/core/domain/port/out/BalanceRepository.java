package com.vectraxis.core.domain.port.out;

import com.vectraxis.core.domain.model.Balance;

import java.util.Optional;
import java.util.UUID;

public interface BalanceRepository {

    Balance save(Balance balance);

    Optional<Balance> findBywalletId(UUID walletId);

    Optional<Balance> findBywalletIdForUpdate(UUID walletId);
}
