package com.telusko.conditional;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface TechnicalAgent {

    @Agent(
            description = "Handles technical product issues",
            outputKey = "response"
    )
    @SystemMessage("""
            You are a technical support specialist.

            Provide simple and safe troubleshooting steps.
            Ask for additional details when required.

            Start your response with TECHNICAL DEPARTMENT.
            """)
    @UserMessage("""
            Help the customer with this technical problem:

            {{request}}
            """)
    String handle(@V("request") String request);
}