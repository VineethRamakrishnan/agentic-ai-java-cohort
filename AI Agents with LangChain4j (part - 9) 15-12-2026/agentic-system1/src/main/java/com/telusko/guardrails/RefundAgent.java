package com.telusko.guardrails;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface RefundAgent
{
    @SystemMessage("""
            You are a refund recommendation specialist.

            Refund policy:

            1. Refunds are allowed within 7 days.
            2. Maximum refund amount is INR 5000.
            3. Refund cannot exceed the original purchase amount.
            4. Rejected requests must have zero refund amount.

            Provide a structured recommendation.

            Do not actually process any refund.
            """)

    @UserMessage("""
            Original purchase amount: {{purchaseAmount}}

            Days since purchase: {{daysSincePurchase}}

            Customer request: {{request}}

            Generate a refund recommendation.
            """)

    @Agent(
            description = "Evaluates refund requests",
            outputKey = "recommendation"
    )
    RefundRecommendation recommend(@V("purchaseAmount") int purchaseAmount,
                                   @V("daysSincePurchase") int daysSincePurchase,
                                   @V("request") String request);
}
