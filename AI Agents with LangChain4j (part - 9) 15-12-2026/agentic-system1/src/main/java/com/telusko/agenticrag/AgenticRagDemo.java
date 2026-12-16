package com.telusko.agenticrag;

import com.telusko.ModelConfig;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Scanner;

public class AgenticRagDemo
{
    public static void main(String[] args) {
        ChatModel model = ModelConfig.getChatModel();
        KnowledgeBase knowledgeBase=new KnowledgeBase();

        KnowledgeSearchTool searchTool=new KnowledgeSearchTool(knowledgeBase);

        EducationAgent agent = AgenticServices

                .agentBuilder(EducationAgent.class)
                .chatModel(model)
                .tools(searchTool)
                .build();

        Scanner scanner = new Scanner(System.in);

        System.out.println(
                "===== AGENTIC RAG ASSISTANT ====="
        );

        while (true) {

            System.out.print("\nStudent: ");

            String question = scanner.nextLine();

            if (question.equalsIgnoreCase("exit")) {
                break;
            }

            String answer = agent.answer(question);

            System.out.println("\nAssistant: " + answer);
        }

        scanner.close();
    }
}
