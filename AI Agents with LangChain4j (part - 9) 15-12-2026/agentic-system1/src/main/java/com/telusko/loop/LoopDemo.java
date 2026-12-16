package com.telusko.loop;

import com.telusko.ModelConfig;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Map;

public class LoopDemo
{
    public static void main(String[] args)
    {
        ChatModel model = ModelConfig.getChatModel();
        WriterAgent writer = AgenticServices
                .agentBuilder(WriterAgent.class)
                .chatModel(model)
                .build();

        EvaluatorAgent evaluator = AgenticServices
                .agentBuilder(EvaluatorAgent.class)
                .chatModel(model)
                .build();

        ImproverAgent improver = AgenticServices
                .agentBuilder(ImproverAgent.class)
                .chatModel(model)
                .build();

       var loopWorkflow= AgenticServices.loopBuilder()
                .subAgents(evaluator, improver)
                .maxIterations(3)
                .exitCondition(scope -> {

                    double score =
                            scope.readState("score", 0.0);

                    System.out.println(
                            "Current evaluation score: " + score
                    );

                    // Stop once the target score is achieved.

                    return score >= 8.0;
                }).outputKey("article")
                .build();

       var workflow= AgenticServices.sequenceBuilder()
               .subAgents(writer, loopWorkflow, evaluator)
               .output(scope -> {

                   String article =
                           scope.readState("article", "");

                   double score =
                           scope.readState("score", 0.0);

                   String status = score >= 8.0
                           ? "Quality threshold achieved"
                           : "Below quality threshold";

                   return """
                            Final score: %.1f

                            Status: %s

                            Article:
                            %s
                            """.formatted(
                           score,
                           status,
                           article
                   );
               })

               .outputKey("finalReport")
               .build();


       Object result=workflow.invoke(Map.of("topic", "AI Agents in Java"));
        System.out.println(result);


    }

}
