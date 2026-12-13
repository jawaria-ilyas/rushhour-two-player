package rushhour.ui;

import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Move;
import rushhour.model.Vehicle;

/** Converts the player's typed move ("A right 2") into a {@link Move} and back into text. */
public final class MoveParser {

    private MoveParser() {
    }

    /**
     * Reads a move typed by the user.
     *
     * @param board      the current board
     * @param idText     vehicle id, e.g. "C"
     * @param dirText    left/right/up/down
     * @param amountText a positive number, or "out" to slide a hero car out of the grid
     * @return the move
     * @throws IllegalArgumentException if the input makes no sense for this board
     */
    public static Move parse(Board board, String idText, String dirText, String amountText) {
        if (idText == null || idText.length() != 1) {
            throw new IllegalArgumentException("Vehicle id must be one character");
        }
        Vehicle v = board.getVehicle(idText.charAt(0));
        if (v == null || v.exited()) {
            throw new IllegalArgumentException("There is no vehicle '" + idText + "' on the board");
        }
        Direction d = Direction.parse(dirText);
        if (d.orientation() != v.orientation()) {
            throw new IllegalArgumentException("Vehicle " + v.id() + " can only move "
                    + v.orientation().negative().name().toLowerCase() + "/"
                    + v.orientation().positive().name().toLowerCase());
        }
        if ("out".equalsIgnoreCase(amountText)) {
            if (!v.isHero() || d != v.exit()) {
                throw new IllegalArgumentException("Only a hero car can leave, and only through its exit ("
                        + (v.exit() == null ? "none" : v.exit().name().toLowerCase()) + ")");
            }
            if (!board.canExit(v.id())) {
                throw new IllegalArgumentException("The way to the exit is blocked");
            }
            return new Move(v.id(), board.exitSteps(v.id()));
        }
        int n;
        try {
            n = Integer.parseInt(amountText);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Steps must be a number or 'out'");
        }
        if (n < 1) {
            throw new IllegalArgumentException("Steps must be at least 1");
        }
        return new Move(v.id(), n * d.sign());
    }

    /**
     * Writes a move as text, for example "A right 2" or "A right out".
     *
     * @param board the board BEFORE the move
     * @param move  the move
     * @return readable text
     */
    public static String format(Board board, Move move) {
        Vehicle v = board.getVehicle(move.vehicleId());
        Direction d = move.steps() > 0 ? v.orientation().positive() : v.orientation().negative();
        String amount;
        if (board.canExit(v.id()) && move.steps() == board.exitSteps(v.id())) {
            amount = "out";
        } else {
            amount = String.valueOf(Math.abs(move.steps()));
        }
        return v.id() + " " + d.name().toLowerCase() + " " + amount;
    }
}
