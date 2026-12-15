package com.telusko.reliability;

public class ReliableAgentService
{
    private final ReliableAgent primaryAgent;

    private final ReliableAgent fallbackAgent;

    public ReliableAgentService(ReliableAgent primaryAgent, ReliableAgent fallbackAgent)
    {
        this.primaryAgent = primaryAgent;
        this.fallbackAgent = fallbackAgent;
    }

    public String answer(String question) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Question cannot be empty.");
        }
        try {
            System.out.println("Invoking primary agent");
            return RetryExecutor.execute(() -> primaryAgent.answer(question), 3);
        } catch (RuntimeException primaryError) {
            if (Thread.currentThread().isInterrupted()) {

                throw primaryError;
            }

            System.out.println("[PRIMARY] Agent execution failed.");
            System.out.println("[FALLBACK]Switching to fallback agent");
            try {
                return fallbackAgent.answer(question);
            } catch (RuntimeException fallbackError) {
                if (Thread.currentThread().isInterrupted()) {
                    throw fallbackError;
                }
                System.out.println("[FALLBACK] Agent execution failed.");
                return """
                        The AI service is temporarily unavailable.
                        Please try again later.
                        """;

            }
        }
    }
}
