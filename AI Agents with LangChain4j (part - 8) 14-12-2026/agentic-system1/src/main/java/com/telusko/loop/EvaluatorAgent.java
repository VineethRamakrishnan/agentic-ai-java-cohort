package com.telusko.loop;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface EvaluatorAgent {

    @Agent(
            description = "Evaluates technical article quality",
            outputKey = "score"
    )
    @SystemMessage("""
            You are a strict technical content evaluator.

            Evaluate articles using these criteria:

            Technical accuracy: 4 points
            Clarity: 2 points
            Practical example: 2 points
            Completeness: 2 points

            Return a score between 0 and 10.
            Return only the numeric score.
            """)
    @UserMessage("""
            Evaluate the following article:

            {{article}}
            """)

        // Return a numeric value instead of a String.
        // The Java exit condition will use this value.

    double evaluate(@V("article") String article);
}