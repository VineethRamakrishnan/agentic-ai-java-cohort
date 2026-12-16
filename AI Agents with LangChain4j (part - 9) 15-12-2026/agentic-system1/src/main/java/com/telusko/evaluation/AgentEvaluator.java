package com.telusko.evaluation;

import com.telusko.guardrails.RefundAgent;
import com.telusko.guardrails.RefundGuardrail;
import com.telusko.guardrails.RefundRecommendation;

public class AgentEvaluator
{
    private final RefundAgent agent;
    private final RefundGuardrail guardrail= new RefundGuardrail();
    public AgentEvaluator(RefundAgent agent)
    {
        this.agent=agent;
    }

    public boolean evaluate(EvaluationTestCase test)
    {
        System.out.println("Testing : "+ test.name());
        try
        {
            guardrail.validateInput(test.purchaseAmount(), test.daySincePurchase(), test.request());
            RefundRecommendation actual = agent.recommend(test.purchaseAmount(), test.daySincePurchase(), test.request());
            System.out.println("Actual response : "+ actual);
            guardrail.validateOutput(actual, test.purchaseAmount(), test.daySincePurchase());

            //expected vs actual
            boolean approvalMatches= actual.approved() == test.expectedApproval();
            boolean amountMatches = actual.refundAmount() == test.expectedAmount();

            boolean passed = approvalMatches && amountMatches;

            System.out.println("Expected approval: " + test.expectedApproval());

            System.out.println("Expected amount: " + test.expectedAmount());

            System.out.println(passed ? "[PASS]" : "[FAIL]");
            return passed;
        }
        catch(Exception e)
        {
            System.out.println(
                    "[FAIL] " + e.getMessage()
            );

            return false;
        }
    }
}
