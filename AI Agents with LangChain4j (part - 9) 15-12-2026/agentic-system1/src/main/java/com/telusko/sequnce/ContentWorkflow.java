package com.telusko.sequnce;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.V;

public interface ContentWorkflow
{
    @Agent(
            description = "Creates reviewed technical content"
    )

    String generate(

            @V("topic") String topic,

            @V("audience") String audience
    );
}
