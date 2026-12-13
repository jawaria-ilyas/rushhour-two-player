package rushhour.model;

/**
 * A move: slide one vehicle by a number of cells along its axis.
 * Positive steps go right/down, negative steps go left/up.
 *
 * @param vehicleId id of the vehicle to move
 * @param steps     how many cells (not zero)
 */
public record Move(char vehicleId, int steps) {

    /**
     * Creates a move.
     *
     * @throws IllegalArgumentException if steps is 0
     */
    public Move {
        if (steps == 0) {
            throw new IllegalArgumentException("A move must slide at least one cell");
        }
    }

    /** @return text like "A:+2" */
    @Override
    public String toString() {
        return vehicleId + ":" + (steps > 0 ? "+" : "") + steps;
    }
}
