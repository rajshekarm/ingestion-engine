package ems.generator;

import ems.common.OrderAcknowledgment;
import ems.common.OrderEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;

public class LoadGeneratorMain {

    public static void main(String[] args) throws Exception {

        ObjectMapper objectMapper = new ObjectMapper();

        try (TcpOrderClient client =
                     new TcpOrderClient(
                             "localhost",
                             9000,
                             objectMapper)) {

            OrderEvent event = new OrderEvent(
                    "Pershing",
                    "101",
                    "x49",
                    OrderEvent.Type.NEW,
                    "AAPL",
                    OrderEvent.Side.BUY,
                    100,
                    new BigDecimal("100.00")
            );

            long startTime = System.nanoTime();

            client.send(event);

            OrderAcknowledgment acknowledgment =
                    client.receiveAcknowledgment();

            long endTime = System.nanoTime();

            double latencyMs =
                    (endTime - startTime) / 1_000_000.0;

            System.out.println("Acknowledgment: " + acknowledgment);

            System.out.printf(
                    "Round-trip latency: %.3f ms%n",
                    latencyMs
            );
            System.out.println("Order transmitted");
        }
    }
}