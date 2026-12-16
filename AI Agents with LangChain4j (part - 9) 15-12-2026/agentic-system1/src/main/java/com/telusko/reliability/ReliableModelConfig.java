package com.telusko.reliability;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;

import java.time.Duration;

public class ReliableModelConfig
{

    public static ChatModel primaryModel() {

        return OpenAiChatModel.builder()

                .apiKey(System.getenv("OPENAI_API_KEY"))

                // This model does not exist on purpose: the primary call fails,
                // so you can watch the fallback model take over.
                // Use a real name (for example "gpt-4o-mini") to see the primary answer.
                .modelName("gpt-4o-telusko")

                .temperature(0.2)
                .timeout(Duration.ofSeconds(30))
                .maxRetries(0)
                .build();
    }
    public static ChatModel fallbackModel() {

        return OpenAiChatModel.builder()

                .apiKey(System.getenv("OPENAI_API_KEY"))

                .modelName("gpt-4o")

                .temperature(0.2)
                .timeout(Duration.ofSeconds(30))
                .maxRetries(0)
                .build();
    }
}
