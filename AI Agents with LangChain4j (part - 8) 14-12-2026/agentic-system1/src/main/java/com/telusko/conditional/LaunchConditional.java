package com.telusko.conditional;

import com.telusko.ModelConfig;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Map;
import java.util.Scanner;

public class LaunchConditional
{
    public static void main(String[] args)
    {
        System.out.println("Conditional Agents");
        ChatModel model = ModelConfig.getChatModel();

        ClassificationAgent classifier = AgenticServices
                .agentBuilder(ClassificationAgent.class)
                .chatModel(model)
                .build();

        RefundAgent refundAgent = AgenticServices
                .agentBuilder(RefundAgent.class)
                .chatModel(model)
                .build();

        TechnicalAgent technicalAgent = AgenticServices
                .agentBuilder(TechnicalAgent.class)
                .chatModel(model)
                .build();

        GeneralAgent generalAgent = AgenticServices
                .agentBuilder(GeneralAgent.class)
                .chatModel(model)
                .build();

        var conditionalWorkflow = AgenticServices.conditionalBuilder()
                .subAgents(
                        scope ->
                        {
                            String request = scope.readState("request", "");
                            Category category = scope.readState("category", Category.GENERAL);
                            System.out.println("Conditional Workflow: request=" + request + ", category=" + category);
                            return category == Category.REFUND;
                        },

                        refundAgent
                )
                //subAgents(condition, agent))
                .subAgents(
                        scope -> scope.readState(
                                "category", Category.GENERAL
                        ) == Category.TECHNICAL,

                        technicalAgent
                )
                .subAgents(
                        scope -> scope.readState(
                                "category", Category.GENERAL
                        ) == Category.GENERAL,

                        generalAgent
                )
                .outputKey("response")
                .build();

        var finalWorkflow = AgenticServices.sequenceBuilder()
                .subAgents(
                        classifier,
                        conditionalWorkflow
                )
                .outputKey("response")
                .build();
        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.print("\nCustomer: ");

            String request = scanner.nextLine();

            if (request.equalsIgnoreCase("exit")) {
                break;
            }

            Object result = finalWorkflow.invoke(
                    Map.of("request", request)
            );

            System.out.println("\n" + result);
        }

        scanner.close();



    }
}
