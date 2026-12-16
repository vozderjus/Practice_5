import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Random;

final class Solvers {
    private static final double STEP_REWARD = -1.0;
    private static final double DISCOUNT = 0.95;
    private static final double TOLERANCE = 1e-10;
    private static final int MAX_SWEEPS = 10_000;
    private static final double LEARNING_RATE = 0.5;
    private static final double EPSILON_DECAY = 0.995;
    private static final double MIN_EPSILON = 0.05;

    record Search(int[] next, int expanded) {}

    record Planning(int[] next, int sweeps, long updates) {}

    record Training(int[] next, long steps, int successes) {}

    private Solvers() {}

    static Search bfs(Maze maze) {
        int[] next = new int[maze.capacity()];
        Arrays.fill(next, -1);
        int goal = maze.goal();
        next[goal] = goal;
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(goal);
        int expanded = 0;

        // Every corridor is bidirectional, so BFS from the goal plans for all starts.
        while (!queue.isEmpty()) {
            int current = queue.remove();
            expanded++;
            for (int action = 0; action < maze.actionCount(current); action++) {
                int neighbor = maze.step(current, action);
                if (next[neighbor] == -1) {
                    next[neighbor] = current;
                    queue.add(neighbor);
                }
            }
        }
        return new Search(next, expanded);
    }

    static Planning valueIteration(Maze maze) {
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
                    int neighbor = maze.step(state, action);
                    best = Math.max(best, STEP_REWARD + DISCOUNT * values[neighbor]);
                }
                updated[state] = best;
                delta = Math.max(delta, Math.abs(best - values[state]));
                updates++;
            }
            double[] previous = values;
            values = updated;
            updated = previous;
            if (delta < TOLERANCE) {
                int[] next = new int[maze.capacity()];
                for (int state : states) {
                    if (state == goal) {
                        next[state] = goal;
                        continue;
                    }
                    // A fixed reward and discount make ranking by V(next) sufficient.
                    int best = maze.step(state, 0);
                    for (int action = 1; action < maze.actionCount(state); action++) {
                        int neighbor = maze.step(state, action);
                        if (values[neighbor] > values[best]) {
                            best = neighbor;
                        }
                    }
                    next[state] = best;
                }
                return new Planning(next, sweep, updates);
            }
        }
        throw new IllegalStateException("Value Iteration did not converge");
    }

    static Training qLearning(Maze maze, int episodes, int maxSteps, long seed) {
        Random random = new Random(seed);
        int[] states = maze.states();
        int goal = maze.goal();
        double[][] q = new double[maze.capacity()][];
        for (int state : states) {
            q[state] = new double[maze.actionCount(state)];
        }

        long steps = 0;
        int successes = 0;
        double epsilon = 1.0;
        for (int episode = 0; episode < episodes; episode++) {
            int state = maze.start();
            for (int move = 0; move < maxSteps; move++) {
                int action = random.nextDouble() < epsilon
                        ? random.nextInt(q[state].length)
                        : greedyAction(q[state]);
                int neighbor = maze.step(state, action);
                boolean reachedGoal = neighbor == goal;
                double target = STEP_REWARD;
                if (!reachedGoal) {
                    target += DISCOUNT * q[neighbor][greedyAction(q[neighbor])];
                }
                q[state][action] += LEARNING_RATE * (target - q[state][action]);
                steps++;
                if (reachedGoal) {
                    successes++;
                    break;
                }
                state = neighbor;
            }
            epsilon = Math.max(MIN_EPSILON, epsilon * EPSILON_DECAY);
        }

        int[] next = new int[maze.capacity()];
        for (int state : states) {
            next[state] = state == goal ? goal : maze.step(state, greedyAction(q[state]));
        }
        return new Training(next, steps, successes);
    }

    private static int greedyAction(double[] values) {
        int best = 0;
        for (int action = 1; action < values.length; action++) {
            if (values[action] > values[best]) {
                best = action;
            }
        }
        return best;
    }
}
