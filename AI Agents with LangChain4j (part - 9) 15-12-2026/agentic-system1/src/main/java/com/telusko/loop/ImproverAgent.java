package com.telusko.loop;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ImproverAgent {

    // IMPORTANT:
    // The outputKey is "article".
    // It replaces the previous article in AgenticScope.

    @Agent(
            description = "Improves existing technical articles",
            outputKey = "article"
    )
    @SystemMessage("""
            You are an expert technical editor.

            Improve technical accuracy and clarity.
            Add useful practical examples.
            Correct misleading information.
            Return only the improved article.
            Maximum 180 words.
            """)
    @UserMessage("""
            Improve this article:

            {{article}}

            Current evaluation score: {{score}} out of 10.

            Improve the article to achieve a higher score.
            """)
    String improve(

            @V("article") String article,

            @V("score") double score
    );
}