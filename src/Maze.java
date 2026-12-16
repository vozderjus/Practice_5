import java.util.Arrays;

final class Maze implements Environment {
    enum Direction {
        NORTH(-1, 0), EAST(0, 1), SOUTH(1, 0), WEST(0, -1);

        final int rowDelta;
        final int columnDelta;

        Direction(int rowDelta, int columnDelta) {
            this.rowDelta = rowDelta;
            this.columnDelta = columnDelta;
        }
    }

    private static final double STEP_REWARD = -1.0;

    private final int size;
    private final Transition[][] exits;
    private final int[] states;

    Maze(boolean[][] open) {
        size = open.length;
        exits = new Transition[size * size][];
        int[] openStates = new int[exits.length];
        int count = 0;
        Direction[] directions = Direction.values();
        Transition[] neighbors = new Transition[directions.length];
        int goal = goal();
        for (int row = 1; row < size - 1; row++) {
            for (int column = 1; column < size - 1; column++) {
                if (!open[row][column]) {
                    continue;
                }
                int state = index(row, column);
                int degree = 0;
                for (Direction direction : directions) {
                    int nextRow = row + direction.rowDelta;
                    int nextColumn = column + direction.columnDelta;
                    if (open[nextRow][nextColumn]) {
                        int next = index(nextRow, nextColumn);
                        neighbors[degree++] = new Transition(next, STEP_REWARD, next == goal);
                    }
                }
                exits[state] = Arrays.copyOf(neighbors, degree);
                openStates[count++] = state;
            }
        }
        states = Arrays.copyOf(openStates, count);
    }

    private int index(int row, int column) {
        return row * size + column;
    }

    @Override
    public int start() {
        return index(1, 1);
    }

    @Override
    public int goal() {
        return index(size - 2, size - 2);
    }

    @Override
    public int capacity() {
        return exits.length;
    }

    @Override
    public int[] states() {
        return states.clone();
    }

    @Override
    public int actionCount(int state) {
        return exits[state].length;
    }

    @Override
    public Transition step(int state, int action) {
        return exits[state][action];
    }
}
