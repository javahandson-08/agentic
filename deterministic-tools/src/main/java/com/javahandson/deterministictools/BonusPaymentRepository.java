package com.javahandson.deterministictools;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Repository;

/**
 * In-memory stand-in for the bonus_payment table. putIfAbsent plays the role of
 * a UNIQUE constraint on approval_id: two parallel calls cannot both insert.
 */
@Repository
public class BonusPaymentRepository {

    private final ConcurrentMap<String, BonusPayment> byApprovalId = new ConcurrentHashMap<>();
    private final AtomicInteger sequence = new AtomicInteger(9000);

    public Optional<BonusPayment> findByApprovalId(String approvalId) {
        return Optional.ofNullable(byApprovalId.get(approvalId));
    }

    public BonusPayment create(Approval approval) {
        BonusPayment payment = new BonusPayment("BP-" + sequence.incrementAndGet(),
                approval.id(), approval.employeeId(), approval.amount());
        BonusPayment existing = byApprovalId.putIfAbsent(approval.id(), payment);
        return existing != null ? existing : payment;
    }

    public int count() {
        return byApprovalId.size();
    }
}
