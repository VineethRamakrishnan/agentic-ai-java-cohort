package com.telusko.sequnce;

import com.telusko.*;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Map;

public class ContentGeneration
{
    public static void main(String[] args)
    {
        ChatModel model = ModelConfig.getChatModel();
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

        // UntypedAgent: no workflow interface. The inputs go in a Map, keyed by the
        // names the agents read ({{topic}}, {{audience}}), and the result comes back as Object.
        UntypedAgent workflow = AgenticServices.sequenceBuilder()
                .subAgents(
                        researcher,
                        writer,
                        reviewer
                )
                .outputKey("finalContent")
                .build();

        Map<String, Object> inputs = Map.of("topic", "AI Agents vs Agentic AI", "audience", "Java developers");

        Object result = workflow.invoke(inputs);
        System.out.println(result);

        // Typed version (2 Dec class): the ContentWorkflow interface gives a normal
        // method, generate(topic, audience), that returns a String.
//        ContentWorkflow workflow = AgenticServices.sequenceBuilder(ContentWorkflow.class)
//                .subAgents(
//                        researcher,
//                        writer,
//                        reviewer
//                )
//                .outputKey("finalContent")
//                .build();
//
//        String finalContent = workflow.generate("AI Agents vs Agentic AI", "Java developers");
//        System.out.println(finalContent);
    }
}
