package com.telusko.evaluation;

import com.telusko.ModelConfig;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;

public class JudgeLLMDemo
{
    public static void main(String[] args)
    {
        ChatModel chatModel = ModelConfig.getChatModel();
        JudgeAgent judge = AgenticServices
                .agentBuilder(JudgeAgent.class)
                .chatModel(chatModel)
                .build();
        String question = "What is dependency injection in Spring?";
        String poorAnswer = """
                Dependency injection is a database
                technology used to store Java objects.
                """;
        String goodAnswer = """
                Dependency injection is a design pattern
                where an object's dependencies are supplied
                externally instead of being created by
                the object itself.

                In Spring, the IoC container manages
                dependencies and injects them through
                constructors, setters or fields.
                """;
        // Uncomment these two to compare a wrong answer with a good one:
//        evaluateAnswer(judge, question, poorAnswer, "ANSWER1");
//        evaluateAnswer(judge, question, goodAnswer, "ANSWER2");

        String question1="what is spring boot";
        String answer1="Spring boot is java based app development framework used to build application";
        String answer2="It's framework used for spring based app development";
        evaluateAnswer(judge, question1, answer1, "ANSWER1");
        evaluateAnswer(judge, question1, answer2, "ANSWER2");


    }
    private static void evaluateAnswer(
            JudgeAgent judge,

            String question,

            String answer,

            String label
    )
    {
        JudgeResult result = judge.evaluate(question, answer);
        if (result == null || !result.validScores()) {

            System.out.println("Judge returned invalid scores.");

            return;
        }
        System.out.println(
                "\n========== " + label + " =========="
        );

        System.out.println(
                "Accuracy: " + result.accuracy()
        );

        System.out.println(
                "Clarity: " + result.clarity()
        );

        System.out.println(
                "Relevance: " + result.relevance()
        );

        System.out.println(
                "Feedback: " + result.feedback()
        );

        System.out.printf(

                "Average score: %.2f%n",

                result.averageScore()
        );

        if (result.averageScore() >= 8.0

                && result.accuracy() >= 8) {

            System.out.println(
                    "QUALITY CHECK: PASS"
            );

        } else {

            System.out.println(
                    "QUALITY CHECK: FAIL"
            );
        }

    }
}
