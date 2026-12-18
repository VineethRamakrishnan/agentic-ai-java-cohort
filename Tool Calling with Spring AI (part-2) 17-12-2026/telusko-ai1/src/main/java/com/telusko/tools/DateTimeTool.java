package com.telusko.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Component
public class DateTimeTool
{
    @Tool(description = "Get current date and time for user's time zone")
    public String getCurrentDateTime(String timeZone)
    {
        System.out.println("TOOL: getCurrentDateTime " + timeZone);
//        return LocalDateTime.now().toString();
        return ZonedDateTime.now(ZoneId.of(timeZone)).toString();
    }
}
