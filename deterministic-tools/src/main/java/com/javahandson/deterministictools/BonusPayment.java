package com.javahandson.deterministictools;

import java.math.BigDecimal;

public record BonusPayment(String id, String approvalId, String employeeId, BigDecimal amount) {}
