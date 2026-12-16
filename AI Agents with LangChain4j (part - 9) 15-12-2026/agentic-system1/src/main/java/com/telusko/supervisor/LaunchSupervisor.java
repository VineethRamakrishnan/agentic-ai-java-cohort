package com.telusko.supervisor;

import com.telusko.ModelConfig;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.supervisor.SupervisorResponseStrategy;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Scanner;

public class LaunchSupervisor 
{
    public static void main(String[] args)
    {
        ChatModel model = ModelConfig.getChatModel();
        FlightAgent flightAgent = AgenticServices
                .agentBuilder(FlightAgent.class)
                .chatModel(model)
                .tools(new FlightTools())
                .build();

        HotelAgent hotelAgent = AgenticServices
                .agentBuilder(HotelAgent.class)
                .chatModel(model)
                .tools(new HotelTools())
                .build();

        BudgetAgent budgetAgent = AgenticServices
                .agentBuilder(BudgetAgent.class)
                .chatModel(model)
                .tools(new BudgetTools())
                .build();

        TravelSupervisor supervisor = AgenticServices.supervisorBuilder(TravelSupervisor.class)
                .chatModel(model)
                .subAgents(flightAgent,
                        hotelAgent,
                        budgetAgent)
                .maxAgentsInvocations(10)
                .responseStrategy(SupervisorResponseStrategy.SUMMARY)
                .build();

        Scanner scanner = new Scanner(System.in);

        System.out.println("===== AI TRAVEL PLANNER =====");

        System.out.println("Type exit to terminate.");

        while (true) {

            System.out.print("\nUser: ");

            String request = scanner.nextLine();

            if (request.equalsIgnoreCase("exit")) {
                break;
            }

            // One call starts the complete agentic system.
            //
            // The supervisor may invoke one, multiple,
            // or repeatedly invoke specialist agents.

            String result = supervisor.plan(request);

            System.out.println("\n===== TRAVEL RESPONSE =====");

            System.out.println(result);
        }

        scanner.close();
        
    }
}
