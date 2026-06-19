package com.vectraxis.core.adapter.out.persistence;

import com.vectraxis.core.adapter.out.persistence.mapper.WalletMapper;
import com.vectraxis.core.domain.model.Balance;
import com.vectraxis.core.domain.port.out.BalanceRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class BalanceRepositoryAdapter implements BalanceRepository {

    private final BalanceJpaRepository jpaRepository;

    public BalanceRepositoryAdapter(BalanceJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Balance save(Balance balance) {
        return WalletMapper.toDomain(jpaRepository.save(WalletMapper.toEntity(balance)));
    }

    @Override
    public Optional<Balance> findBywalletId(UUID walletId) {
        return jpaRepository.findById(walletId).map(WalletMapper::toDomain);
    }

    @Override
    public Optional<Balance> findBywalletIdForUpdate(UUID walletId) {
        return jpaRepository.findBywalletIdForUpdate(walletId).map(WalletMapper::toDomain);
    }
}
