package com.telusko.supervisor;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.V;

public interface TravelSupervisor
{
    @Agent(
            description = """
                    Coordinates flight, hotel and budget agents
                    to provide travel planning solutions.
                    """,
            outputKey = "travelPlan"
    )
    String plan(@V("request") String request);
}
