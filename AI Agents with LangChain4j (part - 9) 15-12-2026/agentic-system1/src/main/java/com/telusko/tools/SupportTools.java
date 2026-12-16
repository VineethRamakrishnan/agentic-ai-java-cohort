package com.telusko.tools;

import dev.langchain4j.agent.tool.Tool;

public class SupportTools
{
    @Tool("Get order details using the order ID")
    public String getOrderDetails(int orderId) {

        System.out.println(
                "[TOOL] Retrieving order: " + orderId
        );

        return switch (orderId) {

            case 101 -> """
                    Product: Laptop
                    Price: 50000 INR
                    Status: Delivered
                    Days since delivery: 3
                    """;

            case 102 -> """
                    Product: Mobile
                    Price: 25000 INR
                    Status: Delivered
                    Days since delivery: 15
                    """;

            case 103 -> """
                    Product: Headphones
                    Price: 5000 INR
                    Status: In transit
                    """;

            default -> "Order not found";
        };
    }

    // Simulating a knowledge base.
    // Later, this could be replaced with RAG.

    @Tool("Retrieve the company's refund policy")
    public String getRefundPolicy() {

        System.out.println("[TOOL] Reading refund policy");

        return """
                Damaged products can be refunded
                within 7 days of delivery.

                Orders in transit can be cancelled.

                All refunds require human approval.
                """;
    }

    // Deterministic business logic.
    // The LLM does not control the actual rules.

    @Tool("""
            Check damaged-product refund eligibility.
            Use the customer's reported damage status.
            """)
    public String checkRefundEligibility(
            int orderId,
            boolean damaged
    ) {

        System.out.println(
                "[TOOL] Checking refund eligibility"
        );

        return switch (orderId) {

            case 101 -> damaged
                    ? "Eligible for refund"
                    : "Damage must be reported";

            case 102 ->
                    "Not eligible: refund window expired";

            case 103 ->
                    "Order is eligible for cancellation review";

            default -> "Order not found";
        };
    }

    // Simulating an inventory management service.

    @Tool("Check replacement stock for a product")
    public String checkReplacementStock(String product) {

        System.out.println(
                "[TOOL] Checking stock for " + product
        );

        return switch (product.toLowerCase()) {

            case "laptop" -> "5 laptops available";

            case "mobile" -> "Mobile is out of stock";

            case "headphones" -> "10 headphones available";

            default -> "Product not found";
        };
    }
}
