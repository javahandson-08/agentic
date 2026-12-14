package com.javahandson.employees;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository {

    Optional<Employee> findById(String id);

    List<Employee> findAll();

    Employee save(Employee employee);
}
