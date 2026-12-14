package com.javahandson.employees;

import java.math.BigDecimal;

public record Employee(String id, String name, String department, BigDecimal salary, boolean active) {

    public Employee withSalary(BigDecimal newSalary) {
        return new Employee(id, name, department, newSalary, active);
    }
}
