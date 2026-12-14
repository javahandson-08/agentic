package com.javahandson.deterministictools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;

class BonusPaymentToolsTest {

    private final BonusPaymentRepository bonusPayments = new BonusPaymentRepository();
    private final BonusPaymentTools tools =
            new BonusPaymentTools(new ApprovalRepository(), bonusPayments);

    @Test
    void retryReturnsTheFirstPaymentInsteadOfPayingTwice() {
        BonusResult first = tools.submitApprovedBonus("APR-501");
        BonusResult retry = tools.submitApprovedBonus("APR-501");

        assertEquals("SUBMITTED", first.status());
        assertEquals("ALREADY_SUBMITTED", retry.status());
        assertEquals(first.payment(), retry.payment());
        assertEquals(1, bonusPayments.count());
    }

    @Test
    void parallelRetriesStillCreateOnePayment() throws Exception {
        List<Future<BonusResult>> results = new ArrayList<>();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 50; i++) {
                results.add(executor.submit(() -> tools.submitApprovedBonus("APR-501")));
            }
        }
        String paymentId = results.get(0).get().payment().id();
        for (Future<BonusResult> result : results) {
            assertEquals(paymentId, result.get().payment().id());
        }
        assertEquals(1, bonusPayments.count());
    }

    @Test
    void unknownApprovalIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> tools.submitApprovedBonus("APR-999"));
    }
}
