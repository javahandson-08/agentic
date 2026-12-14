package com.javahandson.hrmcp;

import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

/** In-memory stand-in for the HR database. In a real server this is your JPA repository. */
@Repository
public class HrRepository {

    private static final Map<LeaveType, Integer> ENTITLEMENT =
            Map.of(LeaveType.CASUAL, 12, LeaveType.SICK, 10, LeaveType.EARNED, 18);

    private final Map<String, Employee> employees = Map.of(
            "EMP-1029", new Employee("EMP-1029", "Asha Rao", "Engineering", "MGR-7", LocalDate.of(2025, 6, 1)),
            "EMP-1030", new Employee("EMP-1030", "Vikram Shah", "Engineering", "MGR-7", LocalDate.of(2026, 4, 10)),
            "EMP-2001", new Employee("EMP-2001", "Neha Joshi", "Finance", "MGR-9", LocalDate.of(2023, 1, 16)));

    private final Map<String, Map<LeaveType, Integer>> used = Map.of(
            "EMP-1029", Map.of(LeaveType.CASUAL, 4, LeaveType.SICK, 1, LeaveType.EARNED, 6),
            "EMP-1030", Map.of(LeaveType.CASUAL, 2, LeaveType.SICK, 0, LeaveType.EARNED, 0),
            "EMP-2001", Map.of(LeaveType.CASUAL, 9, LeaveType.SICK, 3, LeaveType.EARNED, 11));

    public Optional<Employee> findById(String employeeId) {
        return Optional.ofNullable(employees.get(employeeId));
    }

    public LeaveBalance leaveBalance(String employeeId, LeaveType type) {
        int entitled = ENTITLEMENT.get(type);
        int taken = used.get(employeeId).get(type);
        return new LeaveBalance(employeeId, type, entitled, taken, entitled - taken);
    }
}
