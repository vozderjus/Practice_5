import java.util.ArrayDeque;
import java.util.Arrays;

final class BreadthFirstSearch {
    record Result(int[] next, int expanded) {}

    private BreadthFirstSearch() {}

    static Result search(Maze maze) {
        int[] next = new int[maze.capacity()];
        Arrays.fill(next, -1);
        int goal = maze.goal();
        next[goal] = goal;
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.add(goal);
        int expanded = 0;

        while (!queue.isEmpty()) {
            int current = queue.remove();
            expanded++;
            for (int action = 0; action < maze.actionCount(current); action++) {
                int neighbor = maze.step(current, action).nextState();
                if (next[neighbor] == -1) {
                    next[neighbor] = current;
                    queue.add(neighbor);
                }
            }
        }
        return new Result(next, expanded);
    }
}
