package com.telusko.metrics;

import com.telusko.ModelConfig;
import com.telusko.sequnce.ContentReviewer;
import com.telusko.sequnce.ContentWriter;
import com.telusko.sequnce.ResearchAgent;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

import java.util.List;
import java.util.Map;

public class TokenMetricsDemo
{

    public static void main(String[] args)
    {
        ModelMetricsListener listener=new ModelMetricsListener();
        OpenAiChatModel model = OpenAiChatModel.builder()
                .apiKey(System.getenv("OPENAI_API_KEY"))
                .modelName("gpt-4o-mini")
                .temperature(0.2)
                .listeners(List.of(listener))
                .build();

        ResearchAgent researcher = AgenticServices

                .agentBuilder(ResearchAgent.class)

                .chatModel(model)

                .build();


        ContentWriter writer = AgenticServices

                .agentBuilder(ContentWriter.class)

                .chatModel(model)

                .build();


        ContentReviewer reviewer = AgenticServices

                .agentBuilder(ContentReviewer.class)

                .chatModel(model)
                .build();

        var workflow = AgenticServices.sequenceBuilder()
                .subAgents(
                        researcher,
                        writer,
                        reviewer
                )
                .outputKey("finalContent")
                .build();
        long startTime = System.nanoTime();
        try
        {
            Object result = workflow.invoke(Map.of(
                    "topic", "Spring Boot and AI",
                    "audience", "Java Developers"
            ));
            System.out.println("Final Content "+ result);
        }
        finally
        {
            long durationMs =

                    (System.nanoTime() - startTime)

                            / 1_000_000;
            listener.printReport();
            // 0.15 and 0.60 are the gpt-4o-mini prices in USD per 1 million input and output tokens.
            // Change them if you change the model: https://openai.com/api/pricing
            double cost = CostCalculator.calculate(

                    listener.getInputTokens(),

                    listener.getOutputTokens(),

                    0.15,

                    0.60
            );
            System.out.println("Workflow latency: " + durationMs + " ms");
            System.out.printf("Estimated cost: $%.6f%n", cost);

        }


    }
}
