package com.telusko.context;

public record StudentProfile(
        String name,
        String skillLevel,
        String existingSkills,
        String goal,
        int dailyMinutes,
        String email,
        String phone
) {
}
