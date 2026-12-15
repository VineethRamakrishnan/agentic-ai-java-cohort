package com.telusko.nestedworkflow;


import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ReportAgent {

    @Agent(
            description = "Generates product management reports",
            outputKey = "managementReport"
    )
    @SystemMessage("""
            You are a senior product management analyst.

            Combine sentiment, quality and pricing analysis.

            Generate a professional management report.

            Include:
            1. Overall customer satisfaction
            2. Major product problems
            3. Pricing concerns
            4. Recommended business actions

            Use only the information provided.
            """)
    @UserMessage("""
            Create a management report using:

            Sentiment Analysis:
            {{sentiment}}

            Quality Analysis:
            {{quality}}

            Pricing Analysis:
            {{pricing}}
            """)
    String generateReport(

            @V("sentiment") String sentiment,

            @V("quality") String quality,

            @V("pricing") String pricing
    );
}
