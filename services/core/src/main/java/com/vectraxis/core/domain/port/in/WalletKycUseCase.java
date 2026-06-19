package com.vectraxis.core.domain.port.in;

import java.util.List;
import java.util.UUID;

import com.vectraxis.core.domain.model.Wallet;

public interface WalletKycUseCase {

    /**
     * Met à jour les plafonds de tous les wallets actifs d'un utilisateur selon son niveau KYC.
     */
    List<Wallet> applyKycLimits(UUID userId, int kycLevel);
}
