package com.javahandson.deterministictools;

import java.util.Map;

import org.springframework.stereotype.Component;

/** The leave rules, made up for the article. */
@Component
public class LeaveRules {

    private final Map<LeaveType, LeaveRule> rules = Map.of(
            LeaveType.CASUAL, new LeaveRule(LeaveType.CASUAL, 12, false),
            LeaveType.SICK, new LeaveRule(LeaveType.SICK, 10, false),
            LeaveType.EARNED, new LeaveRule(LeaveType.EARNED, 18, true),
            LeaveType.MATERNITY, new LeaveRule(LeaveType.MATERNITY, 182, false));

    public LeaveRule ruleFor(LeaveType type) {
        return rules.get(type);
    }
}
