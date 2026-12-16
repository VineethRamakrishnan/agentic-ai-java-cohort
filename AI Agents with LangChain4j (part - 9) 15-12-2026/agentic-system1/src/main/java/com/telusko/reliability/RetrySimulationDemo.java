package com.telusko.reliability;

import java.net.ConnectException;
import java.util.concurrent.atomic.AtomicInteger;

public class RetrySimulationDemo
{
    public static void main(String[] args) {
        AtomicInteger counter = new AtomicInteger(0);
        String result = RetryExecutor.execute(
                () -> {

                    int attempt =
                            counter.incrementAndGet();

                    // Simulate a temporary network failure
                    // during the first two attempts.

                    if (attempt <= 2) {

                        throw new RuntimeException(

                                new ConnectException(
                                        "Simulated connection failure"
                                )
                        );
                    }

                    // Third attempt succeeds.

                    return "Agent execution successful.";
                },

                3
        );

        System.out.println("\nFinal result: " + result);

    }
}
