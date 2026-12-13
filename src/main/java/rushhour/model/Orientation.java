package rushhour.model;

/** The fixed axis a vehicle lives on. A vehicle never rotates. */
public enum Orientation {
    /** Vehicle lies along a row (moves left/right). */
    HORIZONTAL,
    /** Vehicle stands along a column (moves up/down). */
    VERTICAL;

    /**
     * The direction that increases the position (right for horizontal, down for vertical).
     *
     * @return RIGHT or DOWN
     */
    public Direction positive() {
        return this == HORIZONTAL ? Direction.RIGHT : Direction.DOWN;
    }

    /**
     * The direction that decreases the position (left for horizontal, up for vertical).
     *
     * @return LEFT or UP
     */
    public Direction negative() {
        return this == HORIZONTAL ? Direction.LEFT : Direction.UP;
    }

    /**
     * Converts text such as "H", "v", "horizontal" into an Orientation.
     *
     * @param text the text to read
     * @return the matching orientation
     * @throws IllegalArgumentException if the text is not recognised
     */
    public static Orientation parse(String text) {
        if (text != null) {
            switch (text.trim().toLowerCase()) {
                case "h": case "horizontal": return HORIZONTAL;
                case "v": case "vertical": return VERTICAL;
                default: break;
            }
        }
        throw new IllegalArgumentException("Orientation must be H or V, got: " + text);
    }
}
