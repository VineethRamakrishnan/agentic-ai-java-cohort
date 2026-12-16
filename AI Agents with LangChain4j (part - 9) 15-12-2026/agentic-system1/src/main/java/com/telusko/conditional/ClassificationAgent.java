package com.telusko.conditional;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ClassificationAgent
{
    @Agent(
            description = "Classifies customer support requests",
            outputKey = "category"
    )
    @SystemMessage("""
            You are a customer request classification agent.

            Classify requests into exactly one category:

            REFUND:
            Returns, refunds and cancellations.

            TECHNICAL:
            Product defects and technical issues.

            GENERAL:
            All other requests.
            """)
    @UserMessage("""
            Classify this customer request:

            {{request}}
            """)
    Category classify(@V("request") String request);

}
