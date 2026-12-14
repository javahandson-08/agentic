package com.javahandson.deterministictools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * Section 5.4: a write tool that is safe to retry. Add it only to the requests
 * that need it, never as a default tool.
 */
@Component
public class BonusPaymentTools {

    private final ApprovalRepository approvals;
    private final BonusPaymentRepository bonusPayments;

    public BonusPaymentTools(ApprovalRepository approvals, BonusPaymentRepository bonusPayments) {
        this.approvals = approvals;
        this.bonusPayments = bonusPayments;
    }

    @Tool(description = """
            Submits a bonus payment that HR has already approved.
            Safe to retry: the same approvalId never creates a second payment.""")
    public BonusResult submitApprovedBonus(
            @ToolParam(description = "Approval ID created by HR")
            String approvalId) {

        Approval approval = approvals.findById(approvalId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unknown approvalId " + approvalId + ". Never invent an ID."));

        return bonusPayments.findByApprovalId(approvalId)
                .map(BonusResult::alreadySubmitted)
                .orElseGet(() -> BonusResult.submitted(bonusPayments.create(approval)));
    }
}
