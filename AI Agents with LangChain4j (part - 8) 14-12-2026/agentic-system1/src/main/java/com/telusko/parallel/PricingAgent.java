package com.telusko.parallel;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface PricingAgent {

    @Agent(
            description = "Analyzes product value for money",
            outputKey = "pricing"
    )
    @SystemMessage("""
            You are a pricing analyst.

            Focus on pricing and value for money.
            Identify customer concerns about price.
            Keep your analysis concise.
            """)
    @UserMessage("""
            Analyze pricing from these customer reviews:

            {{reviews}}
            """)
    String analyze(@V("reviews") String reviews);
}
