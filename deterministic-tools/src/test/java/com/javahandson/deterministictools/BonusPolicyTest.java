package com.javahandson.deterministictools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

class BonusPolicyTest {

    private final Clock fixedClock = Clock.fixed(
            Instant.parse("2026-11-29T06:30:00Z"), ZoneId.of("Asia/Kolkata"));

    private final BonusPolicy policy = new BonusPolicy(fixedClock);

    @Test
    void fullBonusAfterTwelveMonths() {
        BonusQuote quote = policy.quote(new BigDecimal("1499000.00"),
                LocalDate.of(2025, 6, 1));
        assertEquals(new BigDecimal("149900.00"), quote.bonus());
    }

    @Test
    void halfBonusBetweenSixAndTwelveMonths() {
        BonusQuote quote = policy.quote(new BigDecimal("1499000.00"),
                LocalDate.of(2026, 4, 10));
        assertEquals(new BigDecimal("74950.00"), quote.bonus());
    }

    @Test
    void noBonusInTheFirstSixMonths() {
        BonusQuote quote = policy.quote(new BigDecimal("1499000.00"),
                LocalDate.of(2026, 9, 1));
        assertEquals(new BigDecimal("0.00"), quote.bonus());
    }

    @Test
    void rejectsFutureJoiningDates() {
        assertThrows(IllegalArgumentException.class,
                () -> policy.quote(new BigDecimal("1200000.00"),
                        LocalDate.of(2026, 12, 5)));
    }
}
