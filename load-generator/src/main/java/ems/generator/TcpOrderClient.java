package ems.generator;

import ems.common.OrderAcknowledgment;
import ems.common.OrderEvent;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TcpOrderClient implements AutoCloseable {

    private final Socket socket;
    private final BufferedWriter writer;
    private final ObjectMapper objectMapper;
    private final BufferedReader reader;

    public TcpOrderClient(
            String host,
            int port,
            ObjectMapper objectMapper) throws IOException {

        this.socket = new Socket(host, port);
        this.objectMapper = objectMapper;

        this.writer = new BufferedWriter(
                new OutputStreamWriter(
                        socket.getOutputStream(),
                        StandardCharsets.UTF_8
                )
        );
        this.reader = new BufferedReader(
                new InputStreamReader(
                        socket.getInputStream(),
                        StandardCharsets.UTF_8
                )
        );

        socket.setSoTimeout(5000);
        //The socket timeout prevents the client from waiting indefinitely for a response.
    }

    public void send(OrderEvent event) throws IOException {

        String json = objectMapper.writeValueAsString(event);

        writer.write(json);
        writer.newLine();
        writer.flush();
    }
    public OrderAcknowledgment receiveAcknowledgment()
            throws IOException {

        String response = reader.readLine();

        if (response == null) {
            throw new EOFException(
                    "Connection closed before acknowledgment"
            );
        }

        return objectMapper.readValue(
                response,
                OrderAcknowledgment.class
        );
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}