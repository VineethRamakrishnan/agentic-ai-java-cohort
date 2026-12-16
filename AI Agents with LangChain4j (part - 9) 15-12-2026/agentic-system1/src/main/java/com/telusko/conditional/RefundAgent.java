package com.telusko.conditional;
import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
public interface RefundAgent
{
    @Agent(
            description = "Handles refund and return requests",
            outputKey = "response"
    )
    @SystemMessage("""
            You are a refund support specialist.

            Company demo policy:
            Products may be returned within 7 days,
            subject to eligibility verification.

            Explain the refund process.
            Never claim that a refund has been processed.

            Start your response with REFUND DEPARTMENT.
            """)
    @UserMessage("""
            Respond to this refund request:

            {{request}}
            """)
    String handle(@V("request") String request);
}
