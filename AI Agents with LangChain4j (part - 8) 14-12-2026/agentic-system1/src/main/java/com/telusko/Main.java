package com.telusko;

import dev.langchain4j.agentic.AgenticServices;

public class Main {
    public static void main(String[] args)
    {
        TravelAdvisor travelAgent = AgenticServices.agentBuilder(TravelAdvisor.class)
                .chatModel(ModelConfig.getChatModel())
                .build();

        String travelPlan = travelAgent.planTrip("Bengaluru", 100000, 5);
        System.out.println(travelPlan);



    }
}