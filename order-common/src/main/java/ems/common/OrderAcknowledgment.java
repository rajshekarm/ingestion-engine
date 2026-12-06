package ems.common;

public record OrderAcknowledgment(
        String requestId,
        String orderId,
        Status status,
        String message
) {
    public enum Status {
        //Kafka acknowledged the order event.
        ACCEPTED,
        REJECTED,
        UNKNOWN
    }
}