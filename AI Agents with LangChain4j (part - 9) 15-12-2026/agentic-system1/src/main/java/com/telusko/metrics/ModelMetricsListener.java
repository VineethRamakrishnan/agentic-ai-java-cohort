package com.telusko.metrics;

import dev.langchain4j.model.chat.listener.ChatModelErrorContext;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.chat.listener.ChatModelRequestContext;
import dev.langchain4j.model.chat.listener.ChatModelResponseContext;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

public class ModelMetricsListener implements ChatModelListener
{
    private final AtomicInteger requestCount =
            new AtomicInteger();

    private final AtomicInteger successCount =
            new AtomicInteger();

    private final AtomicInteger errorCount =
            new AtomicInteger();


    private final LongAdder inputTokens =
            new LongAdder();

    private final LongAdder outputTokens =
            new LongAdder();


    @Override
    public void onRequest(ChatModelRequestContext context) {
        int count = requestCount.incrementAndGet();
        System.out.println("\n[LLM REQUEST] Number: " + count);
    }

    @Override
    public void onResponse(ChatModelResponseContext context)
    {
        successCount.incrementAndGet();
        var response = context.chatResponse();
        var usage = response.tokenUsage();
        if (usage == null)
        {
            System.out.println("Token usage is unavailable.");
            return;
        }
        Integer input = usage.inputTokenCount();
        Integer output = usage.outputTokenCount();
        if (input != null) {

            inputTokens.add(input);
        }

        if (output != null) {

            outputTokens.add(output);
        }
        System.out.println("LLM RESPONSE");
        System.out.println("Input Tokens : "+ input);
        System.out.println("Output Tokens : "+ output);

    }

    @Override
    public void onError(ChatModelErrorContext context) {

        errorCount.incrementAndGet();

        System.out.println("[LLM ERROR] "
                        + context.error()
                        .getClass()
                        .getSimpleName()
        );
    }

    public long getInputTokens() {

        return inputTokens.sum();
    }

    public long getOutputTokens() {

        return outputTokens.sum();
    }
    public void printReport() {

        System.out.println(
                "\n========== MODEL METRICS =========="
        );

        System.out.println(
                "Model requests: " + requestCount.get()
        );

        System.out.println(
                "Successful responses: " + successCount.get()
        );

        System.out.println(
                "Model errors: " + errorCount.get()
        );

        System.out.println(
                "Reported input tokens: " + getInputTokens()
        );

        System.out.println(
                "Reported output tokens: " + getOutputTokens()
        );

        System.out.println(
                "Total reported tokens: "
                        + (getInputTokens() + getOutputTokens())
        );

        System.out.println(
                "==================================="
        );
    }
}
