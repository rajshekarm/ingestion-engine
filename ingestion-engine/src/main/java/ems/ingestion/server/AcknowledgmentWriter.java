package ems.ingestion.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import ems.common.OrderAcknowledgment;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;


//This component has three responsibilities:
//- Maintain a bounded acknowledgment queue.
//- Limit outstanding requests using a Semaphore.
//- Ensure only one thread writes to the TCP output stream.

public class AcknowledgmentWriter implements Runnable {

    private final Socket socket;
    private final ObjectMapper objectMapper;

    private final int maxInFlight;

    private final BlockingQueue<OrderAcknowledgment> queue;
    private final Semaphore permits;

    private final AtomicBoolean running =
            new AtomicBoolean(true);

    public AcknowledgmentWriter(
            Socket socket,
            ObjectMapper objectMapper,
            int maxInFlight) {

        this.socket = socket;
        this.objectMapper = objectMapper;
        this.maxInFlight = maxInFlight;

        this.queue = new ArrayBlockingQueue<>(maxInFlight);
        this.permits = new Semaphore(maxInFlight);
    }

    public void reserve() throws InterruptedException, IOException {

        while (running.get()) {

            if (permits.tryAcquire(100, TimeUnit.MILLISECONDS)) {
                return;
            }
        }

        throw new IOException("Acknowledgment writer stopped");
    }

    public void enqueue(OrderAcknowledgment acknowledgment) {

        if (!running.get()) {
            return;
        }

        if (!queue.offer(acknowledgment)) {
            stop();
        }
    }

    @Override
    public void run() {

        try {

            BufferedWriter writer = new BufferedWriter(
                    new OutputStreamWriter(
                            socket.getOutputStream(),
                            StandardCharsets.UTF_8
                    )
            );

            while (running.get()) {

                OrderAcknowledgment ack = queue.take();

                String json = objectMapper.writeValueAsString(ack);

                writer.write(json);
                writer.newLine();
                writer.flush();

                permits.release();
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

        } catch (IOException e) {

            System.err.println(
                    "Acknowledgment writing failed: "
                            + e.getMessage());

        } finally {
            stop();
        }
    }

    public void awaitDrained()
            throws InterruptedException, IOException {

        while (running.get()) {

            if (permits.tryAcquire(
                    maxInFlight, 100, TimeUnit.MILLISECONDS)) {

                permits.release(maxInFlight);
                return;
            }
        }

        throw new IOException("Connection closed before draining");
    }

    public void stop() {

        if (running.getAndSet(false)) {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }
}
