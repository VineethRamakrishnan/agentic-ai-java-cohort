package com.telusko.htl;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface RefundReviewAgent
{
    @SystemMessage("""
        You are a refund review agent.

        Refunds are allowed for damaged products
        within 7 days of delivery.

        Return ELIGIBLE or NOT_ELIGIBLE.

        You can recommend a refund.

        You cannot execute a refund.
        """)

    @UserMessage("""
        Days since delivery: {{days}}
        Product damaged: {{damaged}}
        """)

    @Agent(outputKey = "decision")
    RefundDecision review(@V("days") int days, @V("damaged") boolean damaged);
}
