package ems.generator;

import ems.common.OrderEvent;
import com.fasterxml.jackson.databind.ObjectMapper;

public class LoadGeneratorMain {

    public static void main(String[] args) throws Exception {

        ObjectMapper objectMapper = new ObjectMapper();

        try (TcpOrderClient client =
                     new TcpOrderClient(
                             "localhost",
                             9000,
                             objectMapper)) {

            // TODO: Create an OrderEvent using your
            // existing record constructor.

            // client.send(event);

            System.out.println("Order sent");
        }
    }
}