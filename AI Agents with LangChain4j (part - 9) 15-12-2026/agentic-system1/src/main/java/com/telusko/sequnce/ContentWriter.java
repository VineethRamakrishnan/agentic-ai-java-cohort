package com.telusko.sequnce;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ContentWriter
{
    @SystemMessage("""
                You are a professional technical writer.

                Convert research notes into clear,
                engaging educational content.

                Include practical examples.

                Keep the draft under 250 words.
                """)

    @UserMessage("""
                Topic: {{topic}}

                Audience: {{audience}}

                Research notes:
                {{research}}

                Write the initial content draft.
                """)

    @Agent(
            description = "Writes content using research notes",
            outputKey = "draft"
    )

    String write(

            @V("topic") String topic,

            @V("audience") String audience,

            // This value comes from Agent 1.

            @V("research") String research
    );
}
