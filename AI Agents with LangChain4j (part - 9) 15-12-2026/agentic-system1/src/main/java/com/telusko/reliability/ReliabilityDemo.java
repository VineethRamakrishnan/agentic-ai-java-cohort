package com.telusko.reliability;

import dev.langchain4j.agentic.AgenticServices;

import java.util.Scanner;

public class ReliabilityDemo
{
    public static void main(String[] args)
    {
        ReliableAgent primaryAgent = AgenticServices.agentBuilder(ReliableAgent.class)
                .chatModel(ReliableModelConfig.primaryModel())
                .build();
        ReliableAgent fallbackAgent = AgenticServices.agentBuilder(ReliableAgent.class)
                .chatModel(ReliableModelConfig.fallbackModel())
                .build();

        ReliableAgentService service=new ReliableAgentService(primaryAgent, fallbackAgent);

        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.print("\nUser: ");

            String question = scanner.nextLine();

            if (question.equalsIgnoreCase("exit")) {
                break;
            }

            String response = service.answer(question);

            System.out.println(
                    "\nAssistant: " + response
            );
        }

        scanner.close();
    }
}
