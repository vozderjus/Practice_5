/** A deterministic maze environment with explicit states and locally numbered actions. */
interface Environment {
    record Transition(int nextState, double reward, boolean terminal) {}

    int start();

    int goal();

    int capacity();

    int[] states();

    int actionCount(int state);

    Transition step(int state, int action);
}
