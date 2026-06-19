package com.vectraxis.core.application.service;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.vectraxis.core.domain.model.Wallet;
import com.vectraxis.core.domain.port.out.WalletEventPublisher;
import com.vectraxis.core.domain.port.out.WalletRepository;
import static com.vectraxis.core.support.WalletTestFixtures.USER_ID;
import static com.vectraxis.core.support.WalletTestFixtures.l0Wallet;

@ExtendWith(MockitoExtension.class)
class WalletKycLimitServiceTest {

    @Mock
    WalletRepository coreRepository;

    @Mock
    WalletEventPublisher eventPublisher;

    @InjectMocks
    WalletKycLimitService service;

    @Test
    void applyKycLimits_upgradesActivewallets() {
        UUID walletId = UUID.randomUUID();
        Wallet core = l0Wallet(walletId);
        when(coreRepository.findByUserId(USER_ID)).thenReturn(List.of(core));
        when(coreRepository.save(any(Wallet.class))).thenAnswer(inv -> inv.getArgument(0));

        List<Wallet> updated = service.applyKycLimits(USER_ID, 1);

        assertThat(updated).hasSize(1);
        assertThat(updated.getFirst().kycLevel()).isEqualTo(1);
        assertThat(updated.getFirst().dailyLimit()).isEqualByComparingTo("500");

        verify(eventPublisher).publishLimitsUpdated(updated.getFirst(), 0);
    }

    @Test
    void applyKycLimits_skipsWhenAlreadyAtLevel() {
        UUID walletId = UUID.randomUUID();
        Wallet core = l0Wallet(walletId).applyKycLevel(1);
        when(coreRepository.findByUserId(USER_ID)).thenReturn(List.of(core));

        List<Wallet> updated = service.applyKycLimits(USER_ID, 1);

        assertThat(updated).isEmpty();
        verify(coreRepository, never()).save(any());
        verify(eventPublisher, never()).publishLimitsUpdated(any(), anyInt());
    }

    @Test
    void applyKycLimits_skipsClosedwallets() {
        UUID walletId = UUID.randomUUID();
        Wallet closed = new Wallet(
                walletId, USER_ID, "VS-0000000001", "CDF", Wallet.WalletType.PERSONAL, "Test",
                Wallet.WalletStatus.CLOSED, 0,
                l0Wallet(walletId).dailyLimit(), l0Wallet(walletId).monthlyLimit(),
                l0Wallet(walletId).createdAt(), 0L);
        when(coreRepository.findByUserId(USER_ID)).thenReturn(List.of(closed));

        assertThat(service.applyKycLimits(USER_ID, 1)).isEmpty();
        verify(coreRepository, never()).save(any());
    }
}
