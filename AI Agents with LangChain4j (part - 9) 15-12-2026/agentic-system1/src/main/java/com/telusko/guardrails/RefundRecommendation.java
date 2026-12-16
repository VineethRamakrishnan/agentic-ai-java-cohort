package com.telusko.guardrails;

public record RefundRecommendation(
        boolean approved,
        int refundAmount,
        String reason
) {
}
