import java.util.Random;

final class QLearningAgent {
    private static final double LEARNING_RATE = 0.5;
    private static final double EPSILON_DECAY = 0.995;
    private static final double MIN_EPSILON = 0.05;

    record Result(int[] next, long steps, int successes) {}

    private final Environment environment;
    private final double discount;
    private final long seed;

    QLearningAgent(Environment environment, double discount, long seed) {
        this.environment = environment;
        this.discount = discount;
        this.seed = seed;
    }

    Result train(int episodes, int maxSteps) {
        Random random = new Random(seed);
        int[] states = environment.states();
        double[][] q = new double[environment.capacity()][];
        for (int state : states) {
            q[state] = new double[environment.actionCount(state)];
        }

        long steps = 0;
        int successes = 0;
        double epsilon = 1.0;
        for (int episode = 0; episode < episodes; episode++) {
            int state = environment.start();
            for (int move = 0; move < maxSteps; move++) {
                int action = random.nextDouble() < epsilon
                        ? random.nextInt(q[state].length)
                        : greedyAction(q[state]);
                Environment.Transition transition = environment.step(state, action);
                int neighbor = transition.nextState();
                double target = transition.reward();
                if (!transition.terminal()) {
                    target += discount * q[neighbor][greedyAction(q[neighbor])];
                }
                q[state][action] += LEARNING_RATE * (target - q[state][action]);
                steps++;
                if (transition.terminal()) {
                    successes++;
                    break;
                }
                state = neighbor;
            }
            epsilon = Math.max(MIN_EPSILON, epsilon * EPSILON_DECAY);
        }

        int[] next = new int[environment.capacity()];
        int goal = environment.goal();
        for (int state : states) {
            next[state] = state == goal
                    ? goal
                    : environment.step(state, greedyAction(q[state])).nextState();
        }
        return new Result(next, steps, successes);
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
