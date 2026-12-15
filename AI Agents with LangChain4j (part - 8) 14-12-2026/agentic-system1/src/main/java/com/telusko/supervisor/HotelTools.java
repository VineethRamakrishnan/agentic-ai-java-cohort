package com.telusko.supervisor;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;

public class HotelTools
{
    @Tool("Search hotels and retrieve nightly room prices")
    public String searchHotels(@P("Travel destination") String destination)
    {

        System.out.println(
                "\n[HOTEL TOOL] Searching hotels in "
                        + destination
        );

        return switch (destination.toLowerCase().trim()) {

            case "goa" -> """
                    Available hotel options:

                    Beach Resort: INR 4000 per night
                    Budget Inn: INR 1800 per night
                    City Stay: INR 2500 per night
                    """;

            case "delhi" -> """
                    Available hotel options:

                    Metro Hotel: INR 2200 per night
                    Royal Stay: INR 4500 per night
                    """;

            case "mumbai" -> """
                    Available hotel options:

                    Sea View Hotel: INR 5000 per night
                    Budget Stay: INR 2500 per night
                    """;

            default -> "No simulated hotels available.";
        };
    }
}
