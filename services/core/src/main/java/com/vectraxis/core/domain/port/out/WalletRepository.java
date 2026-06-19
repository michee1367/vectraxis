package com.vectraxis.core.domain.port.out;

import com.vectraxis.core.domain.model.Wallet;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WalletRepository {

    Wallet save(Wallet wallet);

    Optional<Wallet> findById(UUID id);

    Optional<Wallet> findByIdAndUserId(UUID id, UUID userId);

    List<Wallet> findByUserId(UUID userId);

    boolean existsByUserIdAndCurrency(UUID userId, String currency);
}
