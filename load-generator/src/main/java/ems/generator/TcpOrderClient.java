package ems.generator;

import ems.common.OrderEvent;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class TcpOrderClient implements AutoCloseable {

    private final Socket socket;
    private final BufferedWriter writer;
    private final ObjectMapper objectMapper;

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
    }

    public void send(OrderEvent event) throws IOException {

        String json = objectMapper.writeValueAsString(event);

        writer.write(json);
        writer.newLine();
        writer.flush();
    }

    @Override
    public void close() throws IOException {
        socket.close();
    }
}