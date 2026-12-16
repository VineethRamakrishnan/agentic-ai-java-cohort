package com.telusko.context;

import com.telusko.ModelConfig;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Map;
import java.util.Objects;

public class ContextDemo
{
    public static void main(String[] args)
    {
        System.out.println("App started");
        ChatModel model = ModelConfig.getChatModel();
        StudentRepository studentRepo = new StudentRepository();
        StudentProfile student = studentRepo.findStudent();
        LearningPlannerAgent planner = AgenticServices
                .agentBuilder(LearningPlannerAgent.class)
                .chatModel(model)
                .build();

        ScheduleAgent scheduler = AgenticServices
                .agentBuilder(ScheduleAgent.class)
                .chatModel(model)
                .build();
        System.out.println("Agents created");
        var workflow = AgenticServices.sequenceBuilder()
                .subAgents(planner, scheduler)
                .outputKey("schedule")
                .build();
        System.out.println("workflow seq created");
        Map<String, Object> context= Map.of(
                "skillLevel", student.skillLevel(),

                "existingSkills", student.existingSkills(),

                "goal", student.goal(),

                "dailyMinutes", student.dailyMinutes()
        );
        System.out.println("Interact with AI");
        Object result = workflow.invoke(context);
        System.out.println("Learning schedule : "+ result);
    }
}
