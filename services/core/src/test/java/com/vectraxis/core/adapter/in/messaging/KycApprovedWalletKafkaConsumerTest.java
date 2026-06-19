package com.vectraxis.core.adapter.in.messaging;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vectraxis.core.domain.port.in.WalletKycUseCase;
import static com.vectraxis.core.support.WalletTestFixtures.USER_ID;

@ExtendWith(MockitoExtension.class)
class KycApprovedWalletKafkaConsumerTest {

    @Mock
    WalletKycUseCase coreKycUseCase;

    @Spy
    ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @InjectMocks
    KycApprovedWalletKafkaConsumer consumer;

    @Test
    void onKycEvent_approved_appliesLimits() {
        String message = """
                {
                  "eventType": "kyc.approved",
                  "payload": {
                    "userId": "%s",
                    "level": 2,
                    "submissionId": "sub-1",
                    "status": "APPROVED",
                    "riskScore": 0.98
                  }
                }
                """.formatted(USER_ID);

        consumer.onKycEvent(message);

        verify(coreKycUseCase).applyKycLimits(USER_ID, 2);
    }

    @Test
    void onKycEvent_otherEventType_ignored() {
        consumer.onKycEvent("{\"eventType\":\"kyc.rejected\",\"payload\":{}}");

        verifyNoInteractions(coreKycUseCase);
    }

    @Test
    void onKycEvent_invalidJson_doesNotThrow() {
        consumer.onKycEvent("not-json");

        verifyNoInteractions(coreKycUseCase);
    }
}
