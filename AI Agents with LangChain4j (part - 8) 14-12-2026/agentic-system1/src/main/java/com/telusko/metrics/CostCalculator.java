package com.telusko.metrics;

public class CostCalculator
{
    public static double calculate(long inputTokens, long outputTokens, double inputPricePerMillion, double outputPricePerMillion)
    {
        double inputCost = (inputTokens / 1_000_000.0)
                        * inputPricePerMillion;

        double outputCost =
                (outputTokens / 1_000_000.0)
                        * outputPricePerMillion;
        return inputCost + outputCost;

    }
}
