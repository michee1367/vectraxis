package com.vectraxis.core.domain.port.out;

import com.vectraxis.core.domain.model.Balance;
import com.vectraxis.core.domain.model.Wallet;

import java.util.UUID;

public interface WalletEventPublisher {

    void publishWalletCreated(Wallet wallet);

    void publishBalanceUpdated(UUID walletId, Balance balance);

    void publishLimitsUpdated(Wallet wallet, int previousKycLevel);
}
