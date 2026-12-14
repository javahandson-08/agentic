package com.javahandson.deterministictools;

public record BonusResult(String status, BonusPayment payment) {

    static BonusResult submitted(BonusPayment payment) {
        return new BonusResult("SUBMITTED", payment);
    }

    static BonusResult alreadySubmitted(BonusPayment payment) {
        return new BonusResult("ALREADY_SUBMITTED", payment);
    }
}
