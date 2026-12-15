package com.telusko.guardrails;

public class RefundGuardrail
{
    //input guardrail
    public void validateInput(int purchaseAmount, int daysSincePurchase, String request)
    {
        if(purchaseAmount <=0)
        {
            throw new IllegalArgumentException("Purchase amount must be more than 0");
        }
        if(daysSincePurchase < 0)
        {
            throw  new IllegalArgumentException("Days since purchase cannot be negative");
        }

        if (request == null || request.isBlank()) {

            throw new IllegalArgumentException(
                    "Customer request cannot be empty."
            );
        }

        if (request.length() > 1000) {

            throw new IllegalArgumentException(
                    "Customer request is too long."
            );
        }
    }
    public void validateOutput(RefundRecommendation recommendation, int purchaseAmount, int daysSincePurchase)
    {
        if (recommendation == null) {

            throw new IllegalStateException(
                    "Agent returned an empty recommendation."
            );
        }

        int amount = recommendation.refundAmount();

        if (amount < 0) {

            throw new IllegalStateException(
                    "Refund amount cannot be negative."
            );
        }
        if (amount > 5000) {

            throw new IllegalStateException(
                    "Guardrail violation: Refund exceeds INR 5000."
            );
        }

        if (amount > purchaseAmount) {

            throw new IllegalStateException(
                    "Guardrail violation: Refund exceeds purchase amount."
            );
        }

        if (recommendation.approved()
                && daysSincePurchase > 7) {

            throw new IllegalStateException(
                    "Guardrail violation: Refund period expired."
            );
        }


        if (!recommendation.approved() && amount != 0) {

            throw new IllegalStateException(
                    "Rejected refund must have zero amount."
            );
        }

        if (recommendation.approved() && amount == 0) {

            throw new IllegalStateException(
                    "Approved refund must have a positive amount."
            );
        }

        if (recommendation.reason() == null
                || recommendation.reason().isBlank()) {

            throw new IllegalStateException(
                    "Recommendation must contain a reason."
            );
        }

    }

}
