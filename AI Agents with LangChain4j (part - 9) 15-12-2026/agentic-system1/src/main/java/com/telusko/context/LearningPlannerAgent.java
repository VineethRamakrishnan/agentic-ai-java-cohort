package com.telusko.context;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface LearningPlannerAgent
{
    @SystemMessage("""
            You are an expert software development mentor.

            Generate a personalized learning roadmap.

            Consider the student's existing knowledge
            and current skill level.

            Avoid unnecessarily repeating known topics.
            """)

    @UserMessage("""
            Student skill level: {{skillLevel}}

            Existing skills: {{existingSkills}}

            Career goal: {{goal}}

            Create a concise learning roadmap.
            """)

    @Agent(
            description = "Creates personalized learning roadmaps",
            outputKey = "roadmap"
    )

    String plan(

            @V("skillLevel") String skillLevel,

            @V("existingSkills") String existingSkills,

            @V("goal") String goal
    );
}
