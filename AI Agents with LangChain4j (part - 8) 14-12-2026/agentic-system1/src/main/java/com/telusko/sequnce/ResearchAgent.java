package com.telusko.sequnce;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ResearchAgent
{
    @SystemMessage("""
                You are a technical research specialist.

                Identify important concepts, examples
                and technical points about a topic.

                Use your existing knowledge.

                Do not invent statistics or sources.
                """)

    @UserMessage("""
                Topic: {{topic}}
                Target audience: {{audience}}

                Prepare structured research notes.
                """)

    // The result will be stored with
    // the key "research" in AgenticScope.

    @Agent(
            description = "Prepares technical research notes",
            outputKey = "research"
    )

    String research(

            @V("topic") String topic,

            @V("audience") String audience
    );
}
