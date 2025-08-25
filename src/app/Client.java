package app;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Arrays;
import java.util.Scanner;

public class Client {
    private static final int SERVER_PORT = 8901;

    public static void main(String[] args) {
        try {
            try (
                Socket socket = new Socket("localhost", SERVER_PORT);
                ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
                ObjectInputStream in = new ObjectInputStream(socket.getInputStream())
            ) {
                // Input data to the server
                int numThreads = 30;
                int numberOfRows = 3000;
                int numberOfColumns = 3500;
                int numbers = 30;
                int[] numbersToFill = new int[numbers];
                for (int i = 0; i < numbers; ++i) {
                    numbersToFill[i] = i + 1;
                }

                Scanner scanner = new Scanner(System.in);
                String message = scanner.nextLine();

                long startTime = System.currentTimeMillis();

                out.writeInt(numThreads);
                out.writeInt(numberOfRows);
                out.writeInt(numberOfColumns);
                out.writeObject(numbersToFill);
                out.writeObject(message);

                message = (String) in.readObject();

                if (!message.equals("stop")) {
                    int[][] filledTable = (int[][]) in.readObject();

                    long endTime = System.currentTimeMillis();

                    //displayTable(filledTable);

                    long elapsedTime = endTime - startTime;
                    System.out.println("Execution Time: " + elapsedTime + " ms");
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("There is a problem with the IO", e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("There is a problem with class casting", e);
        }
    }

    private static void displayTable(int[][] table) {
        for (int i = 0; i < table.length; ++i) {
            System.out.println(Arrays.toString(table[i]));
        }
    }

}
