package com.telusko.context;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ScheduleAgent
{
    @SystemMessage("""
            You are a learning schedule specialist.

            Create realistic study schedules.

            Respect the student's daily time availability.
            Include practical exercises.
            """)

    @UserMessage("""
            Learning roadmap:

            {{roadmap}}

            Available study time per day:
            {{dailyMinutes}} minutes.

            Create a practical weekly study schedule.
            """)

    @Agent(
            description = "Creates personalized study schedules",
            outputKey = "schedule"
    )

    String schedule(

            @V("roadmap") String roadmap,

            @V("dailyMinutes") int dailyMinutes
    );
}
