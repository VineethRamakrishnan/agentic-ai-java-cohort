package com.telusko.mcpapp1.web;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mcp/api")
public class MCPController
{
    private final ChatClient chatClient;

    public MCPController(ChatClient.Builder chatClientBuilder,
                         ToolCallbackProvider toolCallbackProvider) {
        var tools = toolCallbackProvider.getToolCallbacks();

        // Print the name, description and input schema of every tool the MCP servers offer.

        for (var tool : tools) {
            System.out.println(
                    "Tool Name: " +
                            tool.getToolDefinition().name()
            );

            System.out.println(
                    "Description: " +
                            tool.getToolDefinition().description()
            );

            System.out.println("Input Schema: " + tool.getToolDefinition().inputSchema());

            System.out.println("-------------------------");
        }
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        You are a helpful AI assistant with access to multiple tools.
                        Use the appropriate tool when the user asks about:
                        - Files in the user's demo folder
                        
                        If a tool is available for the task, use it.
                        Always mention which tool provided the information.
                        """
                )
                .defaultTools(toolCallbackProvider)
                .build();
    }
    @GetMapping("/chat")
    public String getInfo(@RequestParam String question)
    {

        return chatClient.prompt(question)
                .call()
                .content();
    }

}
