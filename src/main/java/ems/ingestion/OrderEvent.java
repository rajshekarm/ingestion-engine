package ems.ingestion;

import java.math.BigDecimal;

public record OrderEvent(String clientId, String orderId, String requestId,
                         Type type, String symbol, Side side,
                         long quantity, BigDecimal price) {
    public enum Type { NEW, CANCEL, REPLACE }
    public enum Side { BUY, SELL }
    // orderId is stable across NEW/CANCEL/REPLACE; requestId is unique per command.
    public void validate() {
        required(clientId, "clientId");
        required(orderId, "orderId");
        required(requestId, "requestId");
        if (type == null) throw new IllegalArgumentException("type required");
        if (type != Type.CANCEL) {
            required(symbol, "symbol");
            if (side == null || quantity <= 0 || price == null || price.signum() <= 0)
                throw new IllegalArgumentException("side, positive quantity and limit price required");
        }
    }
    private static void required(String s, String field) {
        if (s == null || s.isBlank()) throw new IllegalArgumentException(field + " required");
    }
}
