package com.telusko.service;

import com.telusko.tools.DateTimeTool;
import com.telusko.tools.NewsTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TeluskoService
{
    private OpenAiChatModel model;
    private ChatClient chatClient;
    private DateTimeTool dateTimeTool;
    @Autowired
    private NewsTool newsTool;

    public TeluskoService(ChatClient.Builder builder, OpenAiChatModel model,DateTimeTool dateTimeTool)
    {
        this.dateTimeTool=dateTimeTool;
        this.chatClient= builder.build();
        this.model=model;
    }

    public String getInfo(String prompt)
    {
//       String result= model.call(prompt);
        String response=chatClient.prompt(prompt)
                .call()
                .content();
        return response;

    }
    public String getCurrentDateTime(String prompt)
    {
//        String response=chatClient.prompt(prompt)
//                .tools(dateTimeTool)
//                .call()
//                .content();
//        return response;
         ChatResponse chatResponse = chatClient.prompt(prompt)
                .tools(dateTimeTool)
                .call()
                .chatResponse();
         return chatResponse.getResult().getOutput().getText();


    }
    public String getNews(String prompt)
    {
        ChatResponse chatResponse = chatClient.prompt(prompt)
                .tools(dateTimeTool,newsTool)
                .call()
                .chatResponse();
        return chatResponse.getResult().getOutput().getText();
    }
}
