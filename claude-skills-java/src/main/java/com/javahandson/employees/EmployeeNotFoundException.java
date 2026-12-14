package com.javahandson.employees;

public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(String id) {
        super("No employee " + id);
    }
}
