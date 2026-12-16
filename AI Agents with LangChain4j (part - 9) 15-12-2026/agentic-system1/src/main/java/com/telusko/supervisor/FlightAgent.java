package com.telusko.supervisor;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface FlightAgent
{
    @Agent(
            description = """
                    Searches round-trip flights from Bangalore
                    to a specified destination.

                    Returns flight options and ticket prices.

                    Use this agent when flight information
                    is required.
                    """,
            outputKey = "flightDetails"
    )
    @SystemMessage("""
            You are a flight search specialist.

            Always use the flight search tool.
            Never invent flight prices.
            Clearly identify the data as simulated.
            Never claim that tickets have been booked.
            """)
    @UserMessage("""
            Find round-trip flights to {{destination}}.

            Recommend the cheapest available option.
            """)
    String findFlights(@V("destination") String destination);

}
