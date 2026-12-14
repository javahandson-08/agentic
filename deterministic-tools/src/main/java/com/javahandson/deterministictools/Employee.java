package com.javahandson.deterministictools;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Employee(String id, String name, String managerId,
                       BigDecimal annualSalary, LocalDate joiningDate) {}
