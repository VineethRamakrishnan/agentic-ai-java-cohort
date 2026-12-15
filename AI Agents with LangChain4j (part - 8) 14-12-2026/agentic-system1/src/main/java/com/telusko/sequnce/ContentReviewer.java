package com.telusko.sequnce;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ContentReviewer
{
    @SystemMessage("""
                You are a senior technical editor.

                Review the content for accuracy,
                clarity, readability and relevance.

                Correct misleading statements.

                Remove unnecessary repetition.

                Return the improved final content,
                not just review comments.
                """)

    @UserMessage("""
                Target audience: {{audience}}

                Content draft:
                {{draft}}

                Review and improve the content.
                """)

    @Agent(
            description = "Reviews and improves technical content",
            outputKey = "finalContent"
    )

    String review(

            @V("audience") String audience,

            // This value comes from Agent 2.

            @V("draft") String draft
    );
}
