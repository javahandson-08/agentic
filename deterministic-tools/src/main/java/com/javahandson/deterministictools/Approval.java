package com.javahandson.deterministictools;

import java.math.BigDecimal;

/** A bonus that HR has already approved. The amount lives here, not in the model's arguments. */
public record Approval(String id, String employeeId, BigDecimal amount) {}
