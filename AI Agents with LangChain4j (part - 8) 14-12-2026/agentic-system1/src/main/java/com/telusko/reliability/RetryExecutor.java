package com.telusko.reliability;

import dev.langchain4j.exception.RateLimitException;
import dev.langchain4j.exception.TimeoutException;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.function.Supplier;

public class RetryExecutor
{

    public static <T> T execute(Supplier<T> operation, int maxAttempts) {

        if (maxAttempts < 1) {

            throw new IllegalArgumentException("At least one attempt is required.");
        }
        long delay = 1000;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                System.out.println("[RETRY] Attempt " + attempt + " of " + maxAttempts);

                // Supplier represents the operation
                // that we want to execute.
                //
                // In our case, it is an agent invocation.

                return operation.get();

            }
            catch (RuntimeException e)
            {

                System.out.println("[ERROR] " + e.getClass().getSimpleName());
                if (!isRetryable(e))
                {
                    System.out.println("[RETRY] Non-retryable failure.");
                    throw e;
                }
                if (attempt == maxAttempts)
                {
                    System.out.println("[RETRY] Maximum attempts reached.");
                    throw e;
                }
                System.out.println("[RETRY] Waiting " + delay + " ms");
                try {
                    Thread.sleep(delay);
                }
                catch (InterruptedException interrupted)
                {
                    // Restore the thread interruption flag.
                    // Do not continue retrying a cancelled task.
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException("Retry operation interrupted", interrupted);
                }
                delay = Math.min(delay * 2, 8000);
            }
        }
        throw new IllegalStateException("Unexpected retry execution state.");
    }

    public static boolean isRetryable(Throwable error)
    {
        Throwable current = error;

        while (current != null) {

            if (current instanceof RateLimitException

                    || current instanceof TimeoutException

                    || current instanceof HttpTimeoutException

                    || current instanceof SocketTimeoutException

                    || current instanceof ConnectException) {

                return true;
            }

            current = current.getCause();
        }

        return false;

    }
}
