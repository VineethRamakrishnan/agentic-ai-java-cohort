package com.telusko.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class CalculatorTools
{
    @Tool(description = "Multiply two numbers accurately")
    public double multiply(@ToolParam(description = "first number") double a,
                           @ToolParam(description = "second number") double b)
    {
        System.out.println("calc tool to multiply");
        return a*b;
    }
}
