package com.vectraxis.core.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.vectraxis.core.domain.model.Balance;
import com.vectraxis.core.domain.model.Wallet;
import com.vectraxis.core.domain.port.in.WalletUseCase;
import com.vectraxis.core.domain.port.out.BalanceRepository;
import com.vectraxis.core.domain.port.out.WalletEventPublisher;
import com.vectraxis.core.domain.port.out.WalletRepository;
import static com.vectraxis.core.support.WalletTestFixtures.USER_ID;

@ExtendWith(MockitoExtension.class)
class walletserviceTest {

    @Mock
    WalletRepository coreRepository;

    @Mock
    BalanceRepository balanceRepository;

    @Mock
    WalletEventPublisher eventPublisher;

    @InjectMocks
    WalletService walletservice;

    @Test
    void createcore_initializesL0Limits() {
        when(coreRepository.existsByUserIdAndCurrency(USER_ID, "CDF")).thenReturn(false);
        when(coreRepository.save(any(Wallet.class))).thenAnswer(inv -> inv.getArgument(0));

        Wallet wallet = walletservice.createWallet(
                new WalletUseCase.CreateWalletCommand(USER_ID, "CDF", Wallet.WalletType.PERSONAL, "Principal"));

        assertThat(wallet.kycLevel()).isZero();
        assertThat(wallet.dailyLimit()).isEqualByComparingTo("50");
        assertThat(wallet.monthlyLimit()).isEqualByComparingTo("200");

        ArgumentCaptor<Balance> balanceCaptor = ArgumentCaptor.forClass(Balance.class);
        verify(balanceRepository).save(balanceCaptor.capture());
        assertThat(balanceCaptor.getValue().balance()).isEqualByComparingTo("0");
        verify(eventPublisher).publishWalletCreated(wallet);
    }
}
