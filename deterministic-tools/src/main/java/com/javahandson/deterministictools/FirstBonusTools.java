package com.javahandson.deterministictools;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * Section 4.2: the first version of the tool. It works, but the model has to
 * supply the salary and the joining date. Section 4.3 (BonusTools) fixes that.
 */
@Component
public class FirstBonusTools {

    private final BonusPolicy policy;

    public FirstBonusTools(BonusPolicy policy) {
        this.policy = policy;
    }

    @Tool(description = """
            Calculates an employee's yearly bonus using the company bonus policy.
            Always call this before telling anyone a bonus amount.""")
    public BonusQuote calculateBonus(
            @ToolParam(description = "Annual salary in INR, for example 1499000.00")
            BigDecimal annualSalary,
            @ToolParam(description = "Joining date as yyyy-MM-dd, e.g. 2025-06-01")
            String joiningDate) {

        return policy.quote(annualSalary, LocalDate.parse(joiningDate));
    }
}
