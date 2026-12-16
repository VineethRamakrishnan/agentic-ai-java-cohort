package com.telusko.supervisor;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

public class FlightTools
{
    @Tool("Search round-trip flights from Bangalore")
    public String searchFlights(@P("Travel destination") String destination)
    {

        System.out.println("\n[FLIGHT TOOL] Searching flights to " + destination);

        return switch (destination.toLowerCase().trim()) {

            case "goa" -> """
                    Bangalore to Goa round trip:

                    IndiGo: INR 6000
                    Air India: INR 7500
                    """;

            case "delhi" -> """
                    Bangalore to Delhi round trip:

                    IndiGo: INR 10000
                    Air India: INR 12000
                    """;

            case "mumbai" -> """
                    Bangalore to Mumbai round trip:

                    IndiGo: INR 7000
                    Air India: INR 9000
                    """;

            default -> "No simulated flights available.";
        };
    }
}
