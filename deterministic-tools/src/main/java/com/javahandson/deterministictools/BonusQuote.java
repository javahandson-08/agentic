package com.javahandson.deterministictools;

import java.math.BigDecimal;

public record BonusQuote(BigDecimal annualSalary, long monthsOfService,
                         BigDecimal bonus) {}
