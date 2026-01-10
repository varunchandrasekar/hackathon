package com.example.disputeApp;

import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class DisputeRuleConfig {

    private static final Map<String, Integer> ELIGIBILITY_DAYS = Map.of(
        "DUPLICATE_CHARGE", 30,
        "SERVICE_NOT_DELIVERED", 15,
        "WRONG_AMOUNT", 7,
        "FRAUD_SUSPECTED", 60
    );

    private static final int AUTO_APPROVE_THRESHOLD = 5000;

    public int getEligibilityDays(String disputeType) {
        return ELIGIBILITY_DAYS.getOrDefault(disputeType, 0);
    }

    public int getAutoApproveThreshold() {
        return AUTO_APPROVE_THRESHOLD;
    }

    public boolean isFraud(String disputeType) {
        return "FRAUD_SUSPECTED".equals(disputeType);
    }
}

