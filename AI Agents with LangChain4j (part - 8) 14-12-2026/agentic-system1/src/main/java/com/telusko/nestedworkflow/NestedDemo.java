package com.telusko.nestedworkflow;

import com.telusko.ModelConfig;
import com.telusko.parallel.PricingAgent;
import com.telusko.parallel.QualityAgent;
import com.telusko.parallel.SentimentAgent;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Map;
import java.util.concurrent.Executors;

public class NestedDemo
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


        ReportAgent reportAgent = AgenticServices
                .agentBuilder(ReportAgent.class)
                .chatModel(model)
                .build();


        try (var executor = Executors.newFixedThreadPool(3)) {
            var parallelWorkflow = AgenticServices
                    .parallelBuilder()

                    .subAgents(
                            sentimentAgent,
                            qualityAgent,
                            pricingAgent
                    )

                    .executor(executor)

                    .output(scope -> Map.of(

                            "sentiment",
                            scope.readState("sentiment", ""),

                            "quality",
                            scope.readState("quality", ""),

                            "pricing",
                            scope.readState("pricing", "")
                    ))

                    .outputKey("parallelAnalysis")

                    .build();

            var outerWorkflow = AgenticServices.sequenceBuilder()
                    .subAgents(
                            parallelWorkflow,
                            reportAgent
                    )
                    .outputKey("managementReport")
                    .build();
            String reviews = """
                    The smartphone camera is excellent.
                    
                    Battery life needs improvement.
                    
                    Display quality is very good.
                    
                    The price is too high compared to competitors.
                    
                    Customers appreciate the fast processor.
                    
                    Some users reported heating problems.
                    """;
            Object result = outerWorkflow.invoke(Map.of("reviews", reviews));
            System.out.println("\n===== MANAGEMENT REPORT =====\n");
            System.out.println(result);
        }

        }
}
