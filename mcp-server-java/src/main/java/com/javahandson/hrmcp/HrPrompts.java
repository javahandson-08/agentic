package com.javahandson.hrmcp;

import java.util.List;

import io.modelcontextprotocol.spec.McpSchema.GetPromptResult;
import io.modelcontextprotocol.spec.McpSchema.PromptMessage;
import io.modelcontextprotocol.spec.McpSchema.Role;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import org.springframework.ai.mcp.annotation.McpArg;
import org.springframework.ai.mcp.annotation.McpPrompt;
import org.springframework.stereotype.Component;

/** MCP prompt: a reusable workflow the user picks from the host's prompt menu. */
@Component
public class HrPrompts {

    @McpPrompt(name = "leave-summary",
            description = "Summarise one employee's leave position for their manager.")
    public GetPromptResult leaveSummary(
            @McpArg(name = "employeeId", description = "Employee ID, for example EMP-1029", required = true)
            String employeeId) {
        String text = """
                Summarise the leave position of employee %s for their manager.
                Use the findEmployee tool for the name and the leaveBalance tool for CASUAL, SICK and EARNED.
                Check the numbers against the hr://policies/leave resource.
                Answer in three short bullet points and do not guess any number a tool did not return.
                """.formatted(employeeId);
        return new GetPromptResult("Leave summary for " + employeeId,
                List.of(new PromptMessage(Role.USER, new TextContent(text))));
    }
}
