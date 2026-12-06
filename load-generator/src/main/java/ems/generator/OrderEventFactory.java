package ems.generator;

import ems.common.OrderEvent;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicLong;

public class OrderEventFactory {

    private final AtomicLong orderSequence =
            new AtomicLong(0);

    private final AtomicLong requestSequence =
            new AtomicLong(0);
    private final String generatorId = UUID.randomUUID().toString();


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

        ThreadLocalRandom random = ThreadLocalRandom.current();

        String orderId = generatorId + "-ORD-"
                + orderSequence.incrementAndGet();

        String requestId = generatorId + "-REQ-"
                + requestSequence.incrementAndGet();

        String clientId = CLIENTS[random.nextInt(CLIENTS.length)];

        String symbol = SYMBOLS[random.nextInt(SYMBOLS.length)];

        OrderEvent.Side side = random.nextBoolean()
                ? OrderEvent.Side.BUY
                : OrderEvent.Side.SELL;

        int quantity = random.nextInt(1, 1001);

        BigDecimal price = BigDecimal.valueOf(
                random.nextLong(5000, 50001), 2
        );

        return new OrderEvent(
                clientId,
                orderId,
                requestId,
                OrderEvent.Type.NEW,
                symbol,
                side,
                quantity,
                price
        );
    }
}