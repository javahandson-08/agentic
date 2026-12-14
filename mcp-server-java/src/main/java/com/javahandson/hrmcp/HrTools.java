package com.javahandson.hrmcp;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

/**
 * MCP tools: the model decides when to call them.
 * Spring AI turns each method into a tool with a JSON schema built from its parameters.
 */
@Component
public class HrTools {

    private final HrRepository hr;

    public HrTools(HrRepository hr) {
        this.hr = hr;
    }

    @McpTool(name = "findEmployee",
            description = "Returns name, department, manager and joining date for one employee ID.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false,
                    idempotentHint = true, openWorldHint = false))
    public Employee findEmployee(
            @McpToolParam(description = "Employee ID, for example EMP-1029") String employeeId) {
        return hr.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No employee " + employeeId + ". Ask the user to check the employee ID."));
    }

    @McpTool(name = "leaveBalance",
            description = "Returns entitled, used and remaining days of one leave type for one employee.",
            annotations = @McpTool.McpAnnotations(readOnlyHint = true, destructiveHint = false,
                    idempotentHint = true, openWorldHint = false))
    public LeaveBalance leaveBalance(
            @McpToolParam(description = "Employee ID, for example EMP-1029") String employeeId,
            @McpToolParam(description = "Type of leave") LeaveType type) {
        findEmployee(employeeId); // same "not found" message for unknown IDs
        return hr.leaveBalance(employeeId, type);
    }
}
