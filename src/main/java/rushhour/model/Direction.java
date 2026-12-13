package rushhour.model;

/** One of the four directions a vehicle can slide (or exit) in. */
public enum Direction {
    LEFT(0, -1), RIGHT(0, 1), UP(-1, 0), DOWN(1, 0);

    private final int dRow;
    private final int dCol;

    Direction(int dRow, int dCol) {
        this.dRow = dRow;
        this.dCol = dCol;
    }

    /** @return how the row index changes for one step in this direction */
    public int dRow() {
        return dRow;
    }

    /** @return how the column index changes for one step in this direction */
    public int dCol() {
        return dCol;
    }

    /** @return the axis of this direction (LEFT/RIGHT are horizontal, UP/DOWN vertical) */
    public Orientation orientation() {
        return dRow == 0 ? Orientation.HORIZONTAL : Orientation.VERTICAL;
    }

    /** @return +1 for RIGHT/DOWN, -1 for LEFT/UP */
    public int sign() {
        return (this == RIGHT || this == DOWN) ? 1 : -1;
    }

    /**
     * Converts text like "left", "R", "down" into a Direction.
     *
     * @param text the text to read
     * @return the matching direction
     * @throws IllegalArgumentException if the text is not recognised
     */
    public static Direction parse(String text) {
        if (text != null) {
            switch (text.trim().toLowerCase()) {
                case "l": case "left": return LEFT;
                case "r": case "right": return RIGHT;
                case "u": case "up": return UP;
                case "d": case "down": return DOWN;
                default: break;
            }
        }
        throw new IllegalArgumentException("Direction must be left/right/up/down, got: " + text);
    }

    /**
     * The exit used when the level file does not say one explicitly.
     * Hero A leaves right/down, Hero B leaves left/up. Neutral cars have no exit.
     *
     * @param role        role of the vehicle
     * @param orientation orientation of the vehicle
     * @return the default exit or null for a neutral vehicle
     */
    public static Direction defaultExit(Role role, Orientation orientation) {
        if (role == Role.HERO_A) {
            return orientation.positive();
        }
        if (role == Role.HERO_B) {
            return orientation.negative();
        }
        return null;
    }
}
