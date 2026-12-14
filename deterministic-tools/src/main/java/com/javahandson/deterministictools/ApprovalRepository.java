package com.javahandson.deterministictools;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;

/** In-memory stand-in for the approvals table. */
@Repository
public class ApprovalRepository {

    private final Map<String, Approval> approvals = Map.of(
            "APR-501", new Approval("APR-501", "EMP-1029", new BigDecimal("149900.00")));

    public Optional<Approval> findById(String approvalId) {
        return Optional.ofNullable(approvals.get(approvalId));
    }
}
