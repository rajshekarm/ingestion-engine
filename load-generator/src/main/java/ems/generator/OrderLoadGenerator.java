package ems.generator;

import ems.common.OrderAcknowledgment;
import ems.common.OrderEvent;

import java.io.IOException;

public class OrderLoadGenerator {

    private final TcpOrderClient client;
    private final OrderEventFactory orderFactory;

    public OrderLoadGenerator(
            TcpOrderClient client,
            OrderEventFactory orderFactory) {

        this.client = client;
        this.orderFactory = orderFactory;
    }

    public void generate(int numberOfOrders) throws IOException {

        if (numberOfOrders <= 0) {
            throw new IllegalArgumentException(
                    "Number of orders must be positive");
        }
        LoadTestMetrics metrics = new LoadTestMetrics();
        metrics.start();
        //create orders:
        try {
            for (int i = 0; i < numberOfOrders; i++) {
                OrderEvent event = orderFactory.createOrder();
                long requestStart = System.nanoTime();

                // send order
                client.send(event);

                //  Receive acknowledgments
                OrderAcknowledgment ack = client.receiveAcknowledgment();

                //Record processing time
                long latency = System.nanoTime() - requestStart;

                if (!event.requestId().equals(ack.requestId()))
                    throw new IOException("Acknowledgement mismatch");

                metrics.recordLatency(latency);

                metrics.recordAcknowledgment(ack.status());
            }
        } finally {
            metrics.stop();
            metrics.printReport();
        }

        }
    }
