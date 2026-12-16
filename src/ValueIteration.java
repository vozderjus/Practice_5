final class ValueIteration {
    private static final double TOLERANCE = 1e-10;
    private static final int MAX_SWEEPS = 10_000;

    record Result(int[] next, int sweeps, long updates) {}

    private final Maze maze;
    private final double discount;

    ValueIteration(Maze maze, double discount) {
        this.maze = maze;
        this.discount = discount;
    }

    Result solve() {
        int[] states = maze.states();
        int goal = maze.goal();
        double[] values = new double[maze.capacity()];
        double[] updated = new double[maze.capacity()];
        long updates = 0;

        for (int sweep = 1; sweep <= MAX_SWEEPS; sweep++) {
            double delta = 0.0;
            for (int state : states) {
                if (state == goal) {
                    continue;
                }
                double best = Double.NEGATIVE_INFINITY;
                for (int action = 0; action < maze.actionCount(state); action++) {
                    Environment.Transition transition = maze.step(state, action);
                    double candidate = transition.reward() + discount * values[transition.nextState()];
                    best = Math.max(best, candidate);
                }
                updated[state] = best;
                delta = Math.max(delta, Math.abs(best - values[state]));
                updates++;
            }
            double[] previous = values;
            values = updated;
            updated = previous;
            if (delta < TOLERANCE) {
                return new Result(buildPolicy(states, values, goal), sweep, updates);
            }
        }
        throw new IllegalStateException("Value Iteration did not converge");
    }

    private int[] buildPolicy(int[] states, double[] values, int goal) {
        int[] next = new int[maze.capacity()];
        for (int state : states) {
            if (state == goal) {
                next[state] = goal;
                continue;
            }
            int best = maze.step(state, 0).nextState();
            for (int action = 1; action < maze.actionCount(state); action++) {
                int neighbor = maze.step(state, action).nextState();
                if (values[neighbor] > values[best]) {
                    best = neighbor;
                }
            }
            next[state] = best;
        }
        return next;
    }
}
