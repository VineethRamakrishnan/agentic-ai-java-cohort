package com.telusko.service;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OrderService
{
    // Represents order information.

    public record Order(
            String id,
            String status,
            String trackingId
    ) {}

    // Mock database for classroom demonstration.
    // In production, replace this with a JPA repository.

    private final Map<String, Order> orders = Map.of(

            "ORD101",
            new Order("ORD101", "SHIPPED", "TRK9001"),

            "ORD102",
            new Order("ORD102", "PROCESSING", "")
    );

    public Order findOrder(String orderId) {

        // Standard Java business logic.

        return orders.get(orderId);
    }

    public String track(String trackingId) {

        // Simulates a shipment tracking API.

        if ("TRK9001".equals(trackingId)) {
            return "Bengaluru distribution center";
        }

        return "Tracking ID not found";
    }
}
