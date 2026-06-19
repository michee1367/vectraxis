package com.vectraxis.core.domain.model;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

import static com.vectraxis.core.support.WalletTestFixtures.l0Wallet;

class WalletKycLevelTest {

    @Test
    void applyKycLevel_updatesLimitsAndLevel() {
        Wallet wallet = l0Wallet(UUID.randomUUID());

        Wallet upgraded = wallet.applyKycLevel(1);

        assertThat(upgraded.kycLevel()).isEqualTo(1);
        assertThat(upgraded.dailyLimit()).isEqualByComparingTo("500");
        assertThat(upgraded.monthlyLimit()).isEqualByComparingTo("5000");
        assertThat(upgraded.id()).isEqualTo(wallet.id());
        assertThat(upgraded.status()).isEqualTo(wallet.status());
    }
}
