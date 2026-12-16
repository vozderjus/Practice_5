import java.util.ArrayDeque;
import java.util.Random;

final class MazeGenerator {
    private static final int SIZE = 15;

    private MazeGenerator() {}

    static Maze generate(long seed) {
        Random random = new Random(seed);
        boolean[][] open = new boolean[SIZE][SIZE];
        ArrayDeque<Integer> stack = new ArrayDeque<>();
        open[1][1] = true;
        stack.push(index(1, 1));
        Maze.Direction[] directions = Maze.Direction.values();
        int[] candidates = new int[directions.length];

        while (!stack.isEmpty()) {
            int current = stack.peek();
            int row = current / SIZE;
            int column = current % SIZE;
            int count = 0;
            for (Maze.Direction direction : directions) {
                int nextRow = row + 2 * direction.rowDelta;
                int nextColumn = column + 2 * direction.columnDelta;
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
}
