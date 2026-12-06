package ems.generator;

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

            client.send(event);

            System.out.println("Order transmitted");
        }
    }
}