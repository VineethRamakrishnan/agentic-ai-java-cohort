package com.telusko.observability;

import com.telusko.ModelConfig;
import com.telusko.sequnce.ContentReviewer;
import com.telusko.sequnce.ContentWriter;
import com.telusko.sequnce.ResearchAgent;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Map;

public class ObservabilityDemo
{
    public static void main(String[] args)
    {
        ChatModel model = ModelConfig.getChatModel();
        AgentExecutionListener listener = new AgentExecutionListener();
        ResearchAgent researcher = AgenticServices
                .agentBuilder(ResearchAgent.class)
                .chatModel(model)
                .listener(listener)
                .build();

        ContentWriter writer = AgenticServices
                .agentBuilder(ContentWriter.class)
                .chatModel(model)
                .listener(listener)
                .build();


        ContentReviewer reviewer = AgenticServices
                .agentBuilder(ContentReviewer.class)
                .chatModel(model)
                .listener(listener)
                .build();

        var workflow=AgenticServices.sequenceBuilder()
                .subAgents(
                        researcher,
                        writer,
                        reviewer
                )
                .outputKey("finalContent")

                .build();

        try
        {
            Object result = workflow.invoke(Map.of(
                    "topic", "Agentic AI with java",
                    "audience", "Java Developers"
            ));
            System.out.println("Final Content "+ result);
        }
        finally
        {
            listener.printReport();
        }

    }
}
