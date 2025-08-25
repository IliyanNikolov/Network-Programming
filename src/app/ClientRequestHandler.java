package app;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ClientRequestHandler implements Runnable {
    private Socket clientSocket;

    public ClientRequestHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {
        try (
            ObjectOutputStream out = new ObjectOutputStream(clientSocket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(clientSocket.getInputStream())
        ) {
            int numberOfThreads = in.readInt();
            int numberOfRows = in.readInt();
            int numberOfColumns = in.readInt();
            int[] rowToFill = (int[]) in.readObject();
            int[][] table = new int[numberOfRows][numberOfColumns];

            String message = (String) in.readObject();
            if (!Server.isServerRunning()) {
                message = "stop";
            }
            out.writeObject(message);
            if (message.equals("stop")) {
                Server.stopServer();
            }
            if (!message.equals("stop")) {
                ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);

                for (int i = 0; i < numberOfThreads; ++i) {
                    Runnable task = new RowFiller(table, numberOfRows, numberOfColumns, rowToFill, i, numberOfThreads);
                    executor.execute(task);
                }

                out.writeObject(table);
            }

        } catch (IOException e) {
            throw new RuntimeException("There is a problem with the IO", e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("There is a problem with class casting", e);
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                throw new RuntimeException("There is a problem closing the socket", e);
            }
        }
    }
}
