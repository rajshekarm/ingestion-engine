package ems.ingestion.server;

public class TcpOrderServer {
//Listens on port 9000, accepts TCP connections and
// manages client sockets.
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


            // TODO: Listen for incoming connections

        // TODO: Accept a client connection

        // TODO: Delegate to OrderRequestHandler
    }


}
