package com.javahandson.deterministictools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/** Section 5.2: an enum parameter, so the schema lists only the four allowed values. */
@Component
public class LeaveTools {

    private final LeaveRules leaveRules;

    public LeaveTools(LeaveRules leaveRules) {
        this.leaveRules = leaveRules;
    }

    @Tool(description = "Returns the yearly days and carry-forward rule for a leave type")
    public LeaveRule leaveRule(
            @ToolParam(description = "Type of leave") LeaveType type) {
        return leaveRules.ruleFor(type);
    }
}
