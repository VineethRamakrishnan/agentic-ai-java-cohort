package com.telusko.evaluation;

public record EvaluationTestCase(
        String name,
        int purchaseAmount,
        int daySincePurchase,
        String request,
        boolean expectedApproval,
        int expectedAmount
) {
}
