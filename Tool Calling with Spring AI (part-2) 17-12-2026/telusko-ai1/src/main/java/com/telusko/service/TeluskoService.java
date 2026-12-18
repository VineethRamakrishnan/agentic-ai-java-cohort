package com.telusko.service;

import com.telusko.tools.CalculatorTools;
import com.telusko.tools.DateTimeTool;
import com.telusko.tools.NewsTool;
import com.telusko.tools.OrderTools;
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
    @Autowired
    private CalculatorTools calcTool;

    @Autowired
    private OrderTools orderTools;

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
    public String calc(String question)
    {
       return chatClient.prompt()
                .user(question)
                .tools(calcTool, dateTimeTool)
                .call()
               .content();

    }

    public String orderService(String question)
    {
        return chatClient.prompt().system(
                """
                    You are an order support assistant.

                    Use tools to retrieve order information.

                    Never invent order IDs or order status.

                    Ask for the order ID if it is missing.

                    To find shipment location, first look up
                    the order and retrieve its tracking ID.

                    Then use the tracking tool.

                    Do not track unshipped orders.
                    """
        )
                .user(question)
                // this will expose both methods/tools of order tools class
                .tools(orderTools)
                .call()
                .content();
    }
}
