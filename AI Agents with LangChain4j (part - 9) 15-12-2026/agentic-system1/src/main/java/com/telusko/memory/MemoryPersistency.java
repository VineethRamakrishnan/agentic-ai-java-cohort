package com.telusko.memory;

import com.telusko.ModelConfig;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Scanner;

public class MemoryPersistency
{
    public static void main(String[] args)
    {
        ChatModel model = ModelConfig.getChatModel();
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter conversation ID: ");

        String conversationId = scanner.nextLine();

        FileChatMemoryStore store = new FileChatMemoryStore();
        var memory=MessageWindowChatMemory.builder()
                .id(conversationId)
                .maxMessages(20)
                .chatMemoryStore(store)
                .build();

        PersonalAssistant assistant = AgenticServices.agentBuilder(PersonalAssistant.class)
                .chatModel(model)
                .chatMemory(memory)
                .build();

        // Type "clear" to wipe this conversation's file, "exit" to quit.
        // Run again with the same ID and the assistant still remembers you.
        while (true) {

            System.out.print("\nUser: ");

            String message = scanner.nextLine();

            if (message.equalsIgnoreCase("exit")) {
                break;
            }

            // Allow the user to clear the current conversation.

            if (message.equalsIgnoreCase("clear")) {

                memory.clear();

                System.out.println("Memory cleared.");

                continue;
            }

            String response = assistant.chat(message);

            System.out.println("Assistant: " + response);
        }

        scanner.close();
    }
}
