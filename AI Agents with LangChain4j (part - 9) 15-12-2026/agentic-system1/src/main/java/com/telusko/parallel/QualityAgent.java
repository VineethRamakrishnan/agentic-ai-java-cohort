package com.telusko.parallel;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface QualityAgent
{

    @SystemMessage("""
            You are a product quality analyst.

            Identify product strengths, weaknesses and defects.
            Do not invent information.
            Keep your analysis concise.
            """)
    @UserMessage("""
            Analyze product quality from these reviews:

            {{reviews}}
            """)
    @Agent(
            description = "Analyzes product quality and defects",
            outputKey = "quality"
    )
    String analyze(@V("reviews") String reviews);
}
