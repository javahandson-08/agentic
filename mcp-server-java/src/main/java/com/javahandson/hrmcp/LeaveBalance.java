package com.javahandson.hrmcp;

public record LeaveBalance(String employeeId, LeaveType type,
                           int entitled, int used, int remaining) {}
