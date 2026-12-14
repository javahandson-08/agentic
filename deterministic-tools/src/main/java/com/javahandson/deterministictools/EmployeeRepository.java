package com.javahandson.deterministictools;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

/** In-memory stand-in for the employee table. */
@Repository
public class EmployeeRepository {

    private final List<Employee> employees = List.of(
            new Employee("EMP-1029", "Asha Rao", "MGR-7",
                    new BigDecimal("1499000.00"), LocalDate.of(2025, 6, 1)),
            new Employee("EMP-1030", "Vikram Shah", "MGR-7",
                    new BigDecimal("1200000.00"), LocalDate.of(2026, 4, 10)),
            new Employee("EMP-2001", "Neha Joshi", "MGR-9",
                    new BigDecimal("1800000.00"), LocalDate.of(2023, 1, 16)));

    /** Same idea as "WHERE id = ? AND manager_id = ?": another team's employee is simply not found. */
    public Optional<Employee> findByIdAndManagerId(String employeeId, String managerId) {
        return employees.stream()
                .filter(e -> e.id().equals(employeeId) && e.managerId().equals(managerId))
                .findFirst();
    }
}
