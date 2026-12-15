package com.telusko.htl;

import com.telusko.ModelConfig;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.model.chat.ChatModel;

import java.util.Scanner;

public class HumanApproval
{
    public static void main(String[] args)
    {
        ChatModel model = ModelConfig.getChatModel();
        RefundReviewAgent agent = AgenticServices.agentBuilder(RefundReviewAgent.class)
                .chatModel(model)
                .build();
        RefundService service=new RefundService();
        Scanner scanner = new Scanner(System.in);

        int orderId = 101;

        int days = 8;

        boolean damaged = true;

        RefundDecision decision = agent.review(days, damaged);
        System.out.println("Refund Decision: " + decision);

        boolean eligible = damaged && days <= 7
                && days >= 0;
        if(!eligible || decision !=RefundDecision.ELIGIBLE)
        {
            System.out.println("Refund not eligible");
            scanner.close();
            return ;
        }
        System.out.println("Approve refund? (yes/no)");

        String approval = scanner.nextLine();
        if (approval.equalsIgnoreCase("yes")) {

            service.processRefund(orderId);

        } else {

            System.out.println(
                    "Refund rejected by human."
            );
        }

        scanner.close();
    }
}
