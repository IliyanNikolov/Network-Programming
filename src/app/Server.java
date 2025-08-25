package app;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private static final int SERVER_PORT = 8901;
    private static final int MAX_EXECUTOR_THREADS = 2;
    private static boolean SERVER_RUNNING = true;

    public static void main(String[] args) {
        ExecutorService executor = Executors.newFixedThreadPool(MAX_EXECUTOR_THREADS);

        try (ServerSocket serverSocket = new ServerSocket(SERVER_PORT)) {

            Socket clientSocket = null;
            while (true) {
                clientSocket = serverSocket.accept();

                ClientRequestHandler clientHandler = new ClientRequestHandler(clientSocket);
                executor.execute(clientHandler);
                if (!SERVER_RUNNING) {
                    executor.close();
                    break;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("There is a problem with the server socket!", e);
        }
    }

    public static void stopServer() {
        SERVER_RUNNING = false;
    }

    public static boolean isServerRunning() {
        return SERVER_RUNNING;
    }

}
