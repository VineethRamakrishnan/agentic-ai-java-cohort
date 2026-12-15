package com.telusko.observability;

import dev.langchain4j.agentic.observability.AgentInvocationError;
import dev.langchain4j.agentic.observability.AgentListener;
import dev.langchain4j.agentic.observability.AgentRequest;
import dev.langchain4j.agentic.observability.AgentResponse;

import java.util.concurrent.atomic.AtomicInteger;

public class AgentExecutionListener implements AgentListener
{
    private final AtomicInteger invocationCount =
            new AtomicInteger(0);

    private final AtomicInteger successCount =
            new AtomicInteger(0);

    private final AtomicInteger failureCount =
            new AtomicInteger(0);

    @Override
    public void beforeAgentInvocation(AgentRequest request) {
        int count = invocationCount.incrementAndGet();
        System.out.println("\n[AGENT START] " + request.agentName());
        System.out.println("Total invocations so far: " + count);
    }

    @Override
    public void afterAgentInvocation(AgentResponse response) {
        successCount.incrementAndGet();
        System.out.println("[AGENT SUCCESS] " + response.agentName());
        System.out.println("Output: " + response.output());
    }

    @Override
    public void onAgentInvocationError(AgentInvocationError error)
    {
        failureCount.incrementAndGet();
        System.out.println("[AGENT ERROR] Execution failed.");
    }
    @Override
    public boolean inheritedBySubagents() {
        return true;
    }

    public void printReport() {

        System.out.println("\n========== AGENT REPORT ==========");

        System.out.println("Total invocations: " + invocationCount.get());

        System.out.println("Successful invocations: " + successCount.get());

        System.out.println("Failed invocations: " + failureCount.get());

        System.out.println("==================================");
    }

}
