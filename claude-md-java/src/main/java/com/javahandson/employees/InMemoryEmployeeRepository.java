package com.javahandson.employees;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;

/** Sample data so the app runs without a database. */
@Repository
public class InMemoryEmployeeRepository implements EmployeeRepository {

    private final Map<String, Employee> employees = new ConcurrentHashMap<>(Map.of(
            "EMP-1029", new Employee("EMP-1029", "Asha Rao", "Engineering", new BigDecimal("1500000.00"), true),
            "EMP-1030", new Employee("EMP-1030", "Vikram Shah", "Engineering", new BigDecimal("1200000.00"), true),
            "EMP-2001", new Employee("EMP-2001", "Neha Joshi", "Finance", new BigDecimal("1350000.00"), true),
            "EMP-2002", new Employee("EMP-2002", "Rahul Mehta", "Finance", new BigDecimal("980000.00"), false)));

    @Override
    public Optional<Employee> findById(String id) {
        return Optional.ofNullable(employees.get(id));
    }

    @Override
    public List<Employee> findAll() {
        return new ArrayList<>(employees.values());
    }

    @Override
    public Employee save(Employee employee) {
        employees.put(employee.id(), employee);
        return employee;
    }
}
