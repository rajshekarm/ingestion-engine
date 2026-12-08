package ems.generator;

import ems.common.OrderEvent;
import ems.common.OrderAcknowledgment;

import java.io.IOException;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

public class AsyncOrderLoadGenerator {

    private final TcpOrderClient client;
    private final OrderEventFactory orderFactory;
    private final int maxInFlight;

    public AsyncOrderLoadGenerator(
            TcpOrderClient client,
            OrderEventFactory orderFactory,
            int maxInFlight) {

        if (maxInFlight <= 0) {
            throw new IllegalArgumentException(
                    "maxInFlight must be positive");
        }

        this.client = client;
        this.orderFactory = orderFactory;
        this.maxInFlight = maxInFlight;
    }

    public void generate(int numberOfOrders)
            throws Exception {

        if (numberOfOrders <= 0) {
            throw new IllegalArgumentException(
                    "Number of orders must be positive");
        }

        ConcurrentHashMap<String, PendingRequest> pending =
                new ConcurrentHashMap<>();

        Semaphore permits = new Semaphore(maxInFlight);

        LoadTestMetrics metrics = new LoadTestMetrics();

        AtomicReference<Exception> failure =
                new AtomicReference<>();

        Thread receiverThread = new Thread(() -> {

            try {

                for (int i = 0; i < numberOfOrders; i++) {

                    OrderAcknowledgment ack =
                            client.receiveAcknowledgment();

                    PendingRequest request =
                            pending.remove(ack.requestId());

                    if (request == null ||
                            !request.orderId().equals(ack.orderId())) {

                        throw new IOException(
                                "Unexpected acknowledgment: "
                                        + ack.requestId());
                    }

                    long latency = System.nanoTime()
                            - request.startTimeNanos();

                    metrics.recordLatency(latency);

                    metrics.recordAcknowledgment(ack.status());

                    permits.release();
                }

            } catch (Exception e) {

                failure.set(e);
                closeConnection();
            }

        }, "ack-receiver");

        metrics.start();
        receiverThread.start();

        try {

            for (int i = 0; i < numberOfOrders; i++) {

                while (!permits.tryAcquire(
                        100, TimeUnit.MILLISECONDS)) {

                    checkFailure(failure);
                }

                checkFailure(failure);

                OrderEvent event = orderFactory.createOrder();

                pending.put(
                        event.requestId(),
                        new PendingRequest(
                                event.orderId(),
                                System.nanoTime()
                        )
                );

                client.send(event);
            }

            receiverThread.join();

            checkFailure(failure);

        } catch (Exception e) {

            closeConnection();
            receiverThread.join();

            throw e;

        } finally {

            metrics.stop();
            metrics.printReport();

            System.out.println(
                    "Outstanding requests: " + pending.size());
        }
    }

    private void checkFailure(
            AtomicReference<Exception> failure)
            throws IOException {

        if (failure.get() != null) {
            throw new IOException(
                    "Acknowledgment receiver failed",
                    failure.get());
        }
    }

    private void closeConnection() {

        try {
            client.close();
        } catch (IOException ignored) {
        }
    }
}