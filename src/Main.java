import java.util.Locale;

public final class Main {
    private static final long[] DEFAULT_SEEDS = {42, 123, 777, 2025, 2026};
    private static final long AGENT_SEED = 777;
    private static final double DISCOUNT = 0.95;
    private static final int TRAINING_EPISODES = 2_000;
    private static final int MAX_TRAINING_STEPS = 300;

    private record Evaluation(int length, int successes, int episodes) {}

    public static void main(String[] args) {
        long[] seeds = DEFAULT_SEEDS;
        if (args.length > 0) {
            seeds = new long[args.length];
            for (int i = 0; i < args.length; i++) {
                try {
                    seeds[i] = Long.parseLong(args[i]);
                } catch (NumberFormatException exception) {
                    System.err.println("Seed must be a signed 64-bit integer: " + args[i]);
                    System.exit(2);
                }
            }
        }

        System.out.println("| Seed | Метод | Длина пути S → G | Шаги обучения | Успех при обучении | Успех при проверке | Работа без обучения |");
        System.out.println("| ---: | :--- | ---: | ---: | ---: | ---: | :--- |");
        for (long seed : seeds) {
            compare(seed);
        }
    }

    private static void compare(long seed) {
        Maze maze = MazeGenerator.generate(seed);
        BreadthFirstSearch.Result bfs = BreadthFirstSearch.search(maze);
        ValueIteration.Result planning = new ValueIteration(maze, DISCOUNT).solve();
        QLearningAgent.Result training = new QLearningAgent(maze, DISCOUNT, AGENT_SEED)
                .train(TRAINING_EPISODES, MAX_TRAINING_STEPS);

        print(seed, "BFS", evaluate(maze, bfs.next()), "—", "—",
                bfs.expanded() + " вершин");
        print(seed, "Value Iteration", evaluate(maze, planning.next()), "—", "—",
                planning.sweeps() + " проходов, " + planning.updates() + " обновлений");
        print(seed, "Q-learning", evaluate(maze, training.next()), Long.toString(training.steps()),
                rate(training.successes(), TRAINING_EPISODES), "—");
    }

    private static Evaluation evaluate(Maze maze, int[] next) {
        int[] states = maze.states();
        int startLength = -1;
        int successes = 0;
        for (int start : states) {
            if (start == maze.goal()) {
                continue;
            }
            int length = pathLength(maze, next, start, states.length - 1);
            if (length >= 0) {
                successes++;
            }
            if (start == maze.start()) {
                startLength = length;
            }
        }
        return new Evaluation(startLength, successes, states.length - 1);
    }

    private static int pathLength(Maze maze, int[] next, int start, int limit) {
        int state = start;
        for (int moves = 1; moves <= limit; moves++) {
            state = next[state];
            if (state == maze.goal()) {
                return moves;
            }
            if (state < 0) {
                break;
            }
        }
        return -1;
    }

    private static void print(long seed, String method, Evaluation evaluation,
                              String learningSteps, String trainingRate, String planningWork) {
        String length = evaluation.length() < 0 ? "—" : Integer.toString(evaluation.length());
        System.out.printf("| %d | %s | %s | %s | %s | %s | %s |%n",
                seed, method, length, learningSteps, trainingRate,
                rate(evaluation.successes(), evaluation.episodes()), planningWork);
    }

    private static String rate(int successes, int episodes) {
        return String.format(Locale.ROOT, "%d/%d (%.2f%%)", successes, episodes,
                100.0 * successes / episodes);
    }
}
