package com.telusko.tools;

import com.telusko.service.OrderService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class OrderTools
{
    private final OrderService orderService;

    public OrderTools(OrderService orderService) {

        // Inject existing business service.

        this.orderService = orderService;
    }

    @Tool(description = "Look up an order's status and tracking ID using its order ID")
    public Object getOrder(@ToolParam(description = "Order ID such as ORD101") String orderId)
    {

        System.out.println("TOOL: getOrder " + orderId);

        // Validate model-generated arguments.

        if (orderId == null ||
                !orderId.matches("ORD[0-9]{3}")) {

            return "Invalid order ID";
        }

        // Call existing business logic.

        var order = orderService.findOrder(orderId);

        if (order == null) {
            return "Order not found";
        }

        return order;
    }

    @Tool(description = "Find the current shipment location using a known tracking ID")
    public String trackShipment(@ToolParam(description = "Tracking ID returned by order lookup")
                                    String trackingId) {

        System.out.println("TOOL: trackShipment " + trackingId);

        // Validate arguments before calling the service.

        if (trackingId == null ||
                !trackingId.matches("TRK[0-9]{4}")) {

            return "Invalid tracking ID";
        }

        return orderService.track(trackingId);
    }


}
