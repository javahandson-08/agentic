package com.javahandson.deterministictools;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * Section 4.3: the model passes only the employee ID. The salary and joining
 * date come from the database, and the manager ID comes from ToolContext,
 * which Spring AI never sends to the model.
 */
@Component
public class BonusTools {

    private final EmployeeRepository employees;
    private final BonusPolicy policy;

    public BonusTools(EmployeeRepository employees, BonusPolicy policy) {
        this.employees = employees;
        this.policy = policy;
    }

    @Tool(description = """
            Returns the bonus quote for one employee in the signed-in manager's team.
            Always call this before telling the manager any bonus amount.""")
    public BonusQuote getBonusQuote(
            @ToolParam(description = "Employee ID, e.g. EMP-1029")
            String employeeId,
            ToolContext toolContext) {

        String managerId = (String) toolContext.getContext().get("managerId");

        Employee employee = employees.findByIdAndManagerId(employeeId, managerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No employee " + employeeId + " found in your team. "
                        + "Ask the manager to check the employee ID."));

        return policy.quote(employee.annualSalary(), employee.joiningDate());
    }
}
