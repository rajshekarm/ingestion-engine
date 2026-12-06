package ems.ingestion.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;


//Listens on port 9000, accepts TCP connections and
// manages client sockets.
public class TcpOrderServer {

    private final int port;
    private final OrderRequestHandler requestHandler;
    public TcpOrderServer(
            int port,
            OrderRequestHandler requestHandler) {

        this.port = port;
        this.requestHandler = requestHandler;
    }

    public void start() {

        // Create a ServerSocket
        try (ServerSocket serverSocket =
                     new ServerSocket(port)) {

            System.out.println(
                    "Server listening on port " + port);


            //Listen for incoming connections
            while (true) {
                // Accept a client connection
                try (Socket clientSocket =
                             serverSocket.accept()) {

                    System.out.println(
                            "Client connected: "
                                    + clientSocket.getRemoteSocketAddress());

                    //Delegate to OrderRequestHandler
                    requestHandler.handle(clientSocket);

                } catch (IOException e) {
                    System.err.println(
                            "Client communication failed: "
                                    + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }


}
