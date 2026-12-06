package ems.ingestion.server;

import ems.common.OrderAcknowledgment;
import ems.common.OrderEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import ems.ingestion.OrderIngestionService;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

//Reads incoming messages,
//deserializes JSON into OrderEvent and invokes ingest().
public class OrderRequestHandler {

    private final OrderIngestionService ingestionService;
    private final ObjectMapper objectMapper;

    private void sendAcknowledgment(
            BufferedWriter writer,
            OrderAcknowledgment acknowledgment)
            throws IOException {

        String json = objectMapper.writeValueAsString(
                acknowledgment
        );

        writer.write(json);
        writer.newLine();
        writer.flush();
    }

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

        BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(
                        socket.getOutputStream(),
                        StandardCharsets.UTF_8
                )
        );

        String message;

        while ((message = reader.readLine()) != null) {

            OrderEvent event = objectMapper.readValue(
                    message,
                    OrderEvent.class
            );

            OrderAcknowledgment acknowledgment;

            try {

                ingestionService.ingest(event)
                        .toCompletableFuture()
                        .join();

                acknowledgment = new OrderAcknowledgment(
                        event.requestId(),
                        event.orderId(),
                        OrderAcknowledgment.Status.ACCEPTED,
                        "Published to Kafka"
                );

            } catch (Exception e) {

                acknowledgment = new OrderAcknowledgment(
                        event.requestId(),
                        event.orderId(),
                        OrderAcknowledgment.Status.UNKNOWN,
                        "Ingestion could not be confirmed"
                );
            }

            sendAcknowledgment(writer, acknowledgment);
        }
    }
}