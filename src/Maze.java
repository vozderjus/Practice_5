import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Random;

final class Maze {
    private static final int SIZE = 15;
    private static final int[] ROW_DELTA = {-1, 0, 1, 0};
    private static final int[] COLUMN_DELTA = {0, 1, 0, -1};

    private final int[][] exits = new int[SIZE * SIZE][];
    private final int[] states;

    private Maze(boolean[][] open) {
        int[] openStates = new int[exits.length];
        int count = 0;
        int[] neighbors = new int[ROW_DELTA.length];
        for (int row = 1; row < SIZE - 1; row++) {
            for (int column = 1; column < SIZE - 1; column++) {
                if (!open[row][column]) {
                    continue;
                }
                int state = index(row, column);
                int degree = 0;
                for (int direction = 0; direction < ROW_DELTA.length; direction++) {
                    int nextRow = row + ROW_DELTA[direction];
                    int nextColumn = column + COLUMN_DELTA[direction];
                    if (open[nextRow][nextColumn]) {
                        neighbors[degree++] = index(nextRow, nextColumn);
                    }
                }
                exits[state] = Arrays.copyOf(neighbors, degree);
                openStates[count++] = state;
            }
        }
        states = Arrays.copyOf(openStates, count);
    }

    static Maze generate(long seed) {
        Random random = new Random(seed);
        boolean[][] open = new boolean[SIZE][SIZE];
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        open[1][1] = true;
        stack.push(index(1, 1));
        int[] candidates = new int[ROW_DELTA.length];

        while (!stack.isEmpty()) {
            int current = stack.peek();
            int row = current / SIZE;
            int column = current % SIZE;
            int count = 0;
            for (int direction = 0; direction < ROW_DELTA.length; direction++) {
                int nextRow = row + 2 * ROW_DELTA[direction];
                int nextColumn = column + 2 * COLUMN_DELTA[direction];
                if (nextRow > 0 && nextRow < SIZE - 1
                        && nextColumn > 0 && nextColumn < SIZE - 1
                        && !open[nextRow][nextColumn]) {
                    candidates[count++] = index(nextRow, nextColumn);
                }
            }
            if (count == 0) {
                stack.pop();
                continue;
            }
            int next = candidates[random.nextInt(count)];
            int nextRow = next / SIZE;
            int nextColumn = next % SIZE;
            open[(row + nextRow) / 2][(column + nextColumn) / 2] = true;
            open[nextRow][nextColumn] = true;
            stack.push(next);
        }

        // Add passages between rooms so the maze can have alternative routes.
        for (int row = 1; row < SIZE - 1; row++) {
            for (int column = 1; column < SIZE - 1; column++) {
                if ((row + column) % 2 == 1 && !open[row][column]
                        && random.nextDouble() < 0.15) {
                    open[row][column] = true;
                }
            }
        }
        return new Maze(open);
    }

    private static int index(int row, int column) {
        return row * SIZE + column;
    }

    int start() {
        return index(1, 1);
    }

    int goal() {
        return index(SIZE - 2, SIZE - 2);
    }

    int capacity() {
        return exits.length;
    }

    int[] states() {
        return states.clone();
    }

    int actionCount(int state) {
        return exits[state].length;
    }

    int step(int state, int action) {
        return exits[state][action];
    }
}
