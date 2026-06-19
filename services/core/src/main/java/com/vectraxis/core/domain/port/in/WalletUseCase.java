package com.vectraxis.core.domain.port.in;

import com.vectraxis.core.domain.model.Wallet;

import java.util.List;
import java.util.UUID;

public interface WalletUseCase {

    Wallet createWallet(CreateWalletCommand command);

    Wallet getWallet(UUID walletId, UUID userId);

    List<Wallet> listWallets(UUID userId);

    record CreateWalletCommand(UUID userId, String currency, Wallet.WalletType type, String label) {}
}
