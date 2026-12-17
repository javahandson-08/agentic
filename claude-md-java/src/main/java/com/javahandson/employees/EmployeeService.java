package com.javahandson.employees;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class EmployeeService {

    static final int MAX_RAISE_PERCENT = 20;

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public Employee findById(String id) {
        return repository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    /** Raises the salary by 1 to 20 percent. Inactive employees cannot get a raise. */
    public Employee giveRaise(String id, int percent) {
        if (percent < 1 || percent > MAX_RAISE_PERCENT) {
            throw new IllegalArgumentException("Raise must be between 1 and " + MAX_RAISE_PERCENT + " percent");
        }
        Employee employee = findById(id);
        if (!employee.active()) {
            throw new IllegalStateException("Employee " + id + " is not active");
        }
        BigDecimal factor = BigDecimal.ONE.add(BigDecimal.valueOf(percent).movePointLeft(2));
        BigDecimal newSalary = employee.salary().multiply(factor).setScale(2, RoundingMode.HALF_UP);
        return repository.save(employee.withSalary(newSalary));
    }

    /** Active employees of one department, sorted by name. */
    public List<Employee> activeInDepartment(String department) {
        return repository.findAll().stream()
                .filter(Employee::active)
                .filter(e -> e.department().equalsIgnoreCase(department))
                .sorted(Comparator.comparing(Employee::name))
                .toList();
    }
}
