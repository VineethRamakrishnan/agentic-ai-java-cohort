package com.telusko.guardrails;

import com.telusko.ModelConfig;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Scanner;

public class NativeGuardrailDemo
{
    public static void main(String[] args)
    {
        ChatModel model = ModelConfig.getChatModel();

        // The same guardrails also work on a plain AI Service:
        // start with AiServices.builder(SecureAssistant.class) instead.
        SecureAssistant assistant = AgenticServices
                .agentBuilder(SecureAssistant.class)
                .chatModel(model)
                .inputGuardrails(new CustomInputGuardrail())
                .outputGuardrails(new CustomOutputGuardrail())
                .build();

        try (Scanner scanner = new Scanner(System.in)) {

            while (true) {

                System.out.print("\nEnter question: ");

                String question = scanner.nextLine();


                if (question.equalsIgnoreCase("exit")) {

                    break;
                }


                try {


                    // We simply call the AI service.
                    //
                    // Input validation and output
                    // validation happen automatically.

                    String response = assistant.answer(question);


                    System.out.println("\nAssistant: " + response);


                } catch (RuntimeException e)
                {
                    System.out.println(

                            "[REQUEST FAILED] "

                                    + e.getClass()
                                    .getSimpleName()
                    );

                    System.out.println(e.getMessage());
                }

            }
        }
    }
}
