package com.telusko.memory;

import com.telusko.ModelConfig;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Scanner;

public class MemoryDemo
{
    public static void main(String[] args)
    {
        ChatModel model = ModelConfig.getChatModel();

        PersonalAssistant assistant = AgenticServices
                .agentBuilder(PersonalAssistant.class)
                .chatModel(model)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .build();

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("\nUser: ");
            String message = scanner.nextLine();
            if (message.equalsIgnoreCase("exit")) {
                break;
            }
            System.out.println("Assistant: " + assistant.chat(message));
        }

        scanner.close();

    }
}
