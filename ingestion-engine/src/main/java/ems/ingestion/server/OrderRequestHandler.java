package ems.ingestion.server;

import ems.common.OrderEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import ems.ingestion.OrderIngestionService;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

//Reads incoming messages,
//deserializes JSON into OrderEvent and invokes ingest().
public class OrderRequestHandler {

    private final OrderIngestionService ingestionService;
    private final ObjectMapper objectMapper;

    public OrderRequestHandler(
            OrderIngestionService ingestionService,
            ObjectMapper objectMapper) {

        this.ingestionService = ingestionService;
        this.objectMapper = objectMapper;
    }

    public void handle(Socket socket) throws IOException {

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        socket.getInputStream(),
                        StandardCharsets.UTF_8
                )
        );

        String message;

        while ((message = reader.readLine()) != null) {

            System.out.println("Received: " + message);

            OrderEvent event = objectMapper.readValue(
                    message,
                    OrderEvent.class
            );

            ingestionService.ingest(event)
                    .whenComplete((result, exception) -> {

                        if (exception != null) {
                            System.err.println(
                                    "Ingestion failed: "
                                            + exception.getMessage());
                        } else {
                            System.out.println(
                                    "Ingestion successful");
                        }
                    });
        }
    }
}