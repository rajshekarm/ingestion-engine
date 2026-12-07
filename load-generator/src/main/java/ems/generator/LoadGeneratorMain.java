package ems.generator;

import ems.common.OrderAcknowledgment;
import ems.common.OrderEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;

public class LoadGeneratorMain {

    public static void main(String[] args) throws Exception {

        ObjectMapper objectMapper = new ObjectMapper();
        OrderEventFactory orderFactory = new OrderEventFactory();


        try (TcpOrderClient client =
                     new TcpOrderClient(
                             "localhost",
                             9000,
                             objectMapper)) {

            OrderLoadGenerator generator =
                    new OrderLoadGenerator(
                            client,
                            orderFactory
                    );

            generator.generate(1000);

        }
    }
}