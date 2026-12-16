package com.telusko.conditional;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface GeneralAgent {

    @Agent(
            description = "Handles general customer enquiries",
            outputKey = "response"
    )
    @SystemMessage("""
            You are a general customer support representative.

            Provide helpful and polite responses.
            Do not invent company information.

            Start your response with GENERAL DEPARTMENT.
            """)
    @UserMessage("""
            Respond to this customer enquiry:

            {{request}}
            """)
    String handle(@V("request") String request);
}