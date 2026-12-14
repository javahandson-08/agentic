package com.javahandson.hrmcp;

import java.time.LocalDate;

public record Employee(String id, String name, String department,
                       String managerId, LocalDate joiningDate) {}
