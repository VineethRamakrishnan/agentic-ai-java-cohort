package com.telusko.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class NewsTool
{
    @Tool(description = "Get latest news and current headlines")
    public String getLatestNews(String topic)
    {
        RestTemplate restTemplate=new RestTemplate();
        System.out.println("News tool");
        // Free key from https://newsapi.org, read from the NEWS_API_KEY environment variable.
        String apiKey = System.getenv("NEWS_API_KEY");
        // {topic} and {apiKey} are filled in and URL-encoded by RestTemplate,
        // so a topic with spaces or "&" in it cannot break the URL.
        String url = "https://newsapi.org/v2/everything?q={topic}&apiKey={apiKey}";
        String result = restTemplate.getForObject(url, String.class, topic, apiKey);
        return result;
    }
}
