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
    private static final int MAX_IN_FLIGHT = 256;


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

    public void handle(Socket socket) throws IOException, InterruptedException {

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

        AcknowledgmentWriter ackWriter =
                new AcknowledgmentWriter(
                        socket,
                        objectMapper,
                        MAX_IN_FLIGHT
                );

        Thread writerThread = new Thread(
                ackWriter,
                "ack-writer"
        );

        writerThread.start();

        try{

        String message;

        while ((message = reader.readLine()) != null) {

            OrderEvent event = objectMapper.readValue(
                    message,
                    OrderEvent.class
            );

            OrderAcknowledgment acknowledgment;

            try {

                ingestionService.ingest(event)
                        .whenComplete((result, exception) -> {

                            OrderAcknowledgment ack =
                                    createAcknowledgment(
                                            event,
                                            exception
                                    );

                            ackWriter.enqueue(ack);
                        });

            } catch (RuntimeException e) {

                ackWriter.enqueue(
                        createAcknowledgment(event, e)
                );
            }
        }

        ackWriter.awaitDrained();

    } catch (InterruptedException e) {

        Thread.currentThread().interrupt();

    } finally {

        ackWriter.stop();
        writerThread.interrupt();

        try {
            writerThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

        private OrderAcknowledgment createAcknowledgment(
                OrderEvent event,
                Throwable exception) {

            if (exception == null) {

                return new OrderAcknowledgment(
                        event.requestId(),
                        event.orderId(),
                        OrderAcknowledgment.Status.ACCEPTED,
                        "Published to Kafka"
                );
            }

            return new OrderAcknowledgment(
                    event.requestId(),
                    event.orderId(),
                    OrderAcknowledgment.Status.UNKNOWN,
                    "Ingestion could not be confirmed"
            );
        }
}