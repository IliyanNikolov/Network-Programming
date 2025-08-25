package app;

public class RowFiller implements Runnable {
    private final int[][] table;
    private final int numberOfRows;
    private final int numberOfColumns;
    private final int[] rowToFill;
    private final int rowToStart;
    private final int numberOfThreads;

    public RowFiller(int[][] table, int numberOfRows, int numberOfColumns, int[] rowToFill, int rowToStart,
                     int numberOfThreads) {
        this.table = table;
        this.numberOfRows = numberOfRows;
        this.numberOfColumns = numberOfColumns;
        this.rowToFill = rowToFill;
        this.rowToStart = rowToStart;
        this.numberOfThreads = numberOfThreads;
    }

    @Override
    public void run() {
        for (int i = rowToStart; i < numberOfRows; i += numberOfThreads) {
            int[] newRow = new int[numberOfColumns];

            for (int j = 0; j < numberOfColumns; j++) {
                if (j <= rowToFill.length - 1) {
                    newRow[j] = rowToFill[j];
                } else {
                    newRow[j] = 0;
                }
            }

            table[i] = newRow;
        }
    }
}
