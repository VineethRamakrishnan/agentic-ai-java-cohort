package com.telusko.parallel;

import com.telusko.ModelConfig;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Map;
import java.util.concurrent.Executors;

public class ParallelDemo
{
    public static void main(String[] args)
    {
        ChatModel model = ModelConfig.getChatModel();
        SentimentAgent sentimentAgent = AgenticServices
                .agentBuilder(SentimentAgent.class)
                .chatModel(model)
                .build();

        QualityAgent qualityAgent = AgenticServices
                .agentBuilder(QualityAgent.class)
                .chatModel(model)
                .build();

        PricingAgent pricingAgent = AgenticServices
                .agentBuilder(PricingAgent.class)
                .chatModel(model)
                .build();

        try (var executor = Executors.newFixedThreadPool(3))
        {
            var parallelWorkflow = AgenticServices
                    .parallelBuilder()
                    .subAgents(
                            sentimentAgent,
                            qualityAgent,
                            pricingAgent
                    )
                    .executor(executor)
                    .outputKey("report")
                    .output(scope -> {

                        String sentiment =
                                scope.readState("sentiment", "");

                        String quality =
                                scope.readState("quality", "");

                        String pricing =
                                scope.readState("pricing", "");

                        return """
                                SENTIMENT:
                                %s

                                QUALITY:
                                %s

                                PRICING:
                                %s
                                """.formatted(
                                sentiment,
                                quality,
                                pricing
                        );
                    })
                    .build();

            String reviews = """
                    The laptop performance is excellent.
                    Battery life is disappointing.
                    Display quality is amazing.
                    The price is slightly expensive.
                    Build quality is very good.
                    Overall, I am happy with the purchase.
                    """;
            long start = System.currentTimeMillis();

            Object result = parallelWorkflow.invoke(Map.of("reviews", reviews));
            System.out.println(result);
            long end = System.currentTimeMillis();
            System.out.println("Time taken: " + (end - start) + " ms");
        }
    }
}
