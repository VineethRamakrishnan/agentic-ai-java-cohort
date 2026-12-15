package com.telusko;

import com.telusko.tools.SupportTools;
import dev.langchain4j.agentic.AgenticServices;

import java.util.Scanner;

public class CxSupportApp
{
    public static void main(String[] args)
    {
        CustomerSupportAgent supportAgent = AgenticServices
                .agentBuilder(CustomerSupportAgent.class)
                .chatModel(ModelConfig.getChatModel())
                .tools(new SupportTools())
                .build();

//        String investigation = supportAgent.investigate("What is the status of order 101");
//        System.out.println(investigation);
        Scanner scanner = new Scanner(System.in);

        System.out.println("Customer Support Agent Started");
        while (true) {

            System.out.print("\nCustomer: ");

            String request = scanner.nextLine();

            if (request.equalsIgnoreCase("exit")) {
                break;
            }
            String response = supportAgent.investigate(request);

            System.out.println("\nAgent: " + response);
        }

        scanner.close();

    }
}
