package com.telusko.parallel;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface SentimentAgent
{

    @SystemMessage("""
            You are a customer sentiment analyst.

            Identify positive, negative and mixed opinions.
            Keep your analysis concise.
            Use only the provided reviews.
            """)
    @UserMessage("""
            Analyze customer sentiment from these reviews:

            {{reviews}}
            """)
    @Agent(
            description = "Analyzes customer sentiment",
            outputKey = "sentiment"
    )
    String analyze(@V("reviews") String reviews);
}
