package ems.generator;

public record PendingRequest(
        String orderId,
        long startTimeNanos
) {
}