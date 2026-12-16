package com.telusko.loop;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface WriterAgent {

    @Agent(
            description = "Generates technical articles",
            outputKey = "article"
    )
    @SystemMessage("""
            You are a technical content writer.

            Write for beginner Java developers.
            Use simple language.
            Include a definition and a practical example.
            Keep the initial article within 80 words.
            """)
    @UserMessage("""
            Write a technical article about {{topic}}.
            """)
    String write(@V("topic") String topic);
}