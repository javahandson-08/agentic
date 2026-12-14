package com.javahandson.deterministictools;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Service;

/**
 * The bonus rules, made up for the article: 10% of the annual salary after
 * 12 months of service, 5% after 6 months, nothing before that.
 * Plain Java, no AI anywhere, so it can be unit tested on its own.
 */
@Service
public class BonusPolicy {

    private final Clock clock;

    public BonusPolicy(Clock clock) {
        this.clock = clock;
    }

    public BonusQuote quote(BigDecimal annualSalary, LocalDate joiningDate) {
        if (annualSalary == null || annualSalary.signum() <= 0) {
            throw new IllegalArgumentException("annualSalary must be above zero");
        }
        LocalDate today = LocalDate.now(clock);
        if (joiningDate.isAfter(today)) {
            throw new IllegalArgumentException("joiningDate is in the future");
        }

        long months = ChronoUnit.MONTHS.between(joiningDate, today);
        BigDecimal rate = months >= 12 ? new BigDecimal("0.10")
                : months >= 6 ? new BigDecimal("0.05")
                : BigDecimal.ZERO;

        BigDecimal bonus = annualSalary.multiply(rate)
                .setScale(2, RoundingMode.HALF_UP);
        return new BonusQuote(annualSalary, months, bonus);
    }
}
