package com.telusko.supervisor;



import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface BudgetAgent {

    @Agent(
            description = """
                    Calculates total travel expenses.

                    Requires flight cost, hotel price per night,
                    number of nights, other expenses and
                    maximum customer budget.

                    Determines whether a trip is affordable.

                    Use this agent when budget calculation
                    or expense analysis is required.
                    """,

            outputKey = "budgetDetails"
    )
    @SystemMessage("""
            You are a travel budget specialist.

            Always use the budget calculator tool.

            Do not perform arithmetic without the tool.
            Never invent missing flight or hotel prices.

            If required information is missing,
            identify the missing values.

            Explain whether the trip is affordable.
            """)
    @UserMessage("""
            Analyze the following budget request:

            {{budgetRequest}}

            Calculate total expenses and remaining budget.
            """)
    String analyzeBudget(

            @V("budgetRequest") String budgetRequest
    );
}