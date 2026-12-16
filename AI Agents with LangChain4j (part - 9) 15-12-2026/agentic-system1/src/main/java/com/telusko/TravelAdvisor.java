package com.telusko;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface TravelAdvisor
{
    @SystemMessage("""
                You are a professional travel advisor.

                Create practical travel plans based on
                the destination, budget and duration.

                Include:
                - Accommodation suggestions
                - Transportation
                - Places to visit
                - Estimated expenses

                Do not exceed the customer's budget.
                Mention that prices are estimates.
                """)
    @UserMessage("""
                Destination: {{destination}}
                Budget: {{budget}} INR
                Duration: {{days}} days

                Prepare a suitable travel plan.
                """)
    @Agent(
            description = "Create a personalized travel plan based on the destination, budget, and duration.",
            outputKey = "travelPlan"
    )
    String planTrip(@V("destination") String destination, @V("budget") int budget, @V("days") int days);
}
