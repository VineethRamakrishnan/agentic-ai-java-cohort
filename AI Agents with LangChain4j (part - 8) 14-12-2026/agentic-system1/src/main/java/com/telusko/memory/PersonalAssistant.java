package com.telusko.memory;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface PersonalAssistant
{

    @SystemMessage("""
            You are a helpful personal assistant.

            Remember relevant information from
            previous conversation messages.

            If information is unavailable,
            say that you do not know.
            Never invent personal details.
            """)
    @UserMessage("{{message}}")
    @Agent(
            description = "Provides personalized assistance",
            outputKey = "response"
    )
    String chat(@V("message") String message);
}
