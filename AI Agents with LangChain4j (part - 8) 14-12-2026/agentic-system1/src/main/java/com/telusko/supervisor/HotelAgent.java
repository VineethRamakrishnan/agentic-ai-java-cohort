package com.telusko.supervisor;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface HotelAgent {

    @Agent(
            description = """
                    Searches hotel accommodation
                    at a specified destination.

                    Returns hotel options and nightly room prices.

                    Use this agent when accommodation
                    information is required.
                    """,

            outputKey = "hotelDetails"
    )
    @SystemMessage("""
            You are a hotel accommodation specialist.

            Always use the hotel search tool.
            Never invent hotel names or prices.
            Clearly identify the data as simulated.
            Never claim that accommodation has been booked.
            """)
    @UserMessage("""
            Find hotels in {{destination}}.

            Recommend affordable accommodation.
            """)
    String findHotels(@V("destination") String destination);
}