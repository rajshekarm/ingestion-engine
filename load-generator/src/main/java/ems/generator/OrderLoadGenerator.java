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
        int accepted = 0;
        int rejected = 0;
        int unknown = 0;

        long totalLatency = 0L;

        long startTime = System.nanoTime();

        //create orders:
        for(int i=0;i<numberOfOrders;i++) {
            OrderEvent event = orderFactory.createOrder();
            long requestStart = System.nanoTime();

            // send order
            client.send(event);

            //  Receive acknowledgments
            OrderAcknowledgment ack = client.receiveAcknowledgment();

            //Record processing time
            long latency = System.nanoTime() - requestStart;
            totalLatency += latency;

            if (!event.requestId().equals(ack.requestId()))
                throw new IOException("Acknowledgement mismatch");

            switch (ack.status()) {
                case ACCEPTED -> accepted++;
                case REJECTED -> rejected++;
                case UNKNOWN -> unknown++;
            }
        }
            long elapsed = System.nanoTime() - startTime;
            double durationSeconds = elapsed/1_000_000_000.0;

            // Calculate throughput
            double throughput = accepted/durationSeconds;

            double averageLatencyMs = totalLatency/(double)numberOfOrders/1_000_000.0;

            System.out.println("===== Load Test Results =====");
            System.out.println("Total requests: " + numberOfOrders);
            System.out.println("Accepted: " + accepted);
            System.out.println("Rejected: " + rejected);
            System.out.println("Unknown: " + unknown);

            System.out.printf("Duration: %.3f seconds%n",
                    durationSeconds);

            System.out.printf("Throughput: %.2f msgs/sec%n",
                    throughput);

            System.out.printf("Average latency: %.3f ms%n",
                    averageLatencyMs);
        }
    }
