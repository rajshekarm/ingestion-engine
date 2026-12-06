package ems.generator;

import ems.common.OrderEvent;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicLong;

public class OrderEventFactory {

    private final AtomicLong orderSequence =
            new AtomicLong(0);

    private final AtomicLong requestSequence =
            new AtomicLong(0);

    private static final String[] CLIENTS = {
            "CLIENT-001",
            "CLIENT-002",
            "CLIENT-003"
    };

    private static final String[] SYMBOLS = {
            "AAPL",
            "MSFT",
            "NVDA",
            "AMZN",
            "GOOGL"
    };

    public OrderEvent createOrder() {

        // TODO 1: Generate order ID

        // TODO 2: Generate request ID

        // TODO 3: Select client

        // TODO 4: Select symbol

        // TODO 5: Select BUY or SELL

        // TODO 6: Generate quantity and price

        // TODO 7: Construct and return OrderEvent
    }
}