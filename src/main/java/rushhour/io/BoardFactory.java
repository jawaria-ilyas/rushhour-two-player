package rushhour.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Logger;
import rushhour.model.Board;
import rushhour.model.Cell;
import rushhour.model.Coordinates;
import rushhour.model.Direction;
import rushhour.model.Orientation;
import rushhour.model.Role;
import rushhour.model.Vehicle;

/**
 * FACTORY pattern: the one place that knows how to build boards - the hard-coded default,
 * or one read from a text file.
 *
 * <p>File format (lines starting with # are comments):
 * <pre>
 * SIZE 6 12
 * CAR A a3 2 H HERO_A RIGHT
 * CAR C e1 3 V NEUTRAL
 * </pre>
 */
public final class BoardFactory {

    private static final Logger LOG = Logger.getLogger(BoardFactory.class.getName());

    private BoardFactory() {
    }

    /** @return the built-in 6x12 start board (used when no valid file is given) */
    public static Board defaultBoard() {
        Board b = new Board(6, 12);
        b.addVehicle(new Vehicle('A', 2, 0, 2, Orientation.HORIZONTAL, Role.HERO_A, Direction.RIGHT));
        b.addVehicle(new Vehicle('B', 3, 10, 2, Orientation.HORIZONTAL, Role.HERO_B, Direction.LEFT));
        b.addVehicle(new Vehicle('C', 0, 4, 3, Orientation.VERTICAL, Role.NEUTRAL, null));
        b.addVehicle(new Vehicle('D', 3, 3, 2, Orientation.VERTICAL, Role.NEUTRAL, null));
        b.addVehicle(new Vehicle('E', 1, 7, 3, Orientation.VERTICAL, Role.NEUTRAL, null));
        b.addVehicle(new Vehicle('F', 5, 0, 2, Orientation.HORIZONTAL, Role.NEUTRAL, null));
        b.addVehicle(new Vehicle('G', 2, 9, 2, Orientation.VERTICAL, Role.NEUTRAL, null));
        b.addVehicle(new Vehicle('H', 0, 11, 2, Orientation.VERTICAL, Role.NEUTRAL, null));
        return b;
    }

    /**
     * Builds a vehicle from text pieces (used by the file reader and by the editor's "add" command).
     *
     * @param id     one character
     * @param pos    top/left cell, e.g. "c3"
     * @param length number of cells
     * @param orient H or V
     * @param role   A, B or N
     * @param exit   exit direction or null to use the default
     * @return the new vehicle
     * @throws IllegalArgumentException if any piece is invalid
     */
    public static Vehicle parseVehicle(String id, String pos, String length, String orient,
                                       String role, String exit) {
        if (id == null || id.length() != 1) {
            throw new IllegalArgumentException("Vehicle id must be exactly one character: " + id);
        }
        Cell cell = Coordinates.parse(pos);
        int len = Integer.parseInt(length);
        Orientation o = Orientation.parse(orient);
        Role r = Role.parse(role);
        Direction e = (exit != null) ? Direction.parse(exit) : Direction.defaultExit(r, o);
        return new Vehicle(id.charAt(0), cell.row(), cell.col(), len, o, r, e);
    }

    /**
     * Builds a board from the lines of a level file.
     *
     * @param lines the lines
     * @return the board
     * @throws IllegalArgumentException if a line is wrong (the message contains the line number)
     */
    public static Board fromLines(List<String> lines) {
        Board board = null;
        int lineNo = 0;
        for (String line : lines) {
            lineNo++;
            String t = line.trim();
            if (t.isEmpty() || t.startsWith("#")) {
                continue;
            }
            String[] p = t.split("\\s+");
            try {
                switch (p[0].toUpperCase()) {
                    case "SIZE":
                        if (p.length != 3 || board != null) {
                            throw new IllegalArgumentException("Expected exactly one line: SIZE <rows> <cols>");
                        }
                        board = new Board(Integer.parseInt(p[1]), Integer.parseInt(p[2]));
                        break;
                    case "CAR":
                        if (board == null) {
                            throw new IllegalArgumentException("SIZE line must come first");
                        }
                        if (p.length != 6 && p.length != 7) {
                            throw new IllegalArgumentException("Expected: CAR id pos length H|V role [exit]");
                        }
                        board.addVehicle(parseVehicle(p[1], p[2], p[3], p[4], p[5], p.length == 7 ? p[6] : null));
                        break;
                    default:
                        throw new IllegalArgumentException("Unknown keyword '" + p[0] + "'");
                }
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Line " + lineNo + ": " + e.getMessage(), e);
            }
        }
        if (board == null) {
            throw new IllegalArgumentException("The file has no SIZE line");
        }
        return board;
    }

    /**
     * Reads a board from a text file.
     *
     * @param file path of the file
     * @return the board
     * @throws IOException              if the file cannot be read
     * @throws IllegalArgumentException if the content is invalid
     */
    public static Board fromFile(Path file) throws IOException {
        return fromLines(Files.readAllLines(file));
    }

    /**
     * Loads a board from a file, but never fails: if the path is empty, the file is missing,
     * the content is invalid, or a hero car is missing, the default board is returned.
     *
     * @param path file path or null
     * @return the loaded board or the default board
     */
    public static Board loadOrDefault(String path) {
        if (path == null || path.isBlank()) {
            return defaultBoard();
        }
        try {
            Board b = fromFile(Path.of(path));
            if (!b.hasBothHeroes()) {
                throw new IllegalArgumentException("level has no two hero cars");
            }
            LOG.info("Loaded level from " + path);
            return b;
        } catch (IOException | IllegalArgumentException e) {
            LOG.warning("Could not use level file '" + path + "' (" + e.getMessage() + "), using default board");
            return defaultBoard();
        }
    }

    /**
     * Converts a board to the level-file text format.
     *
     * @param board the board
     * @return the text (lines separated by \n)
     */
    public static String toText(Board board) {
        StringBuilder sb = new StringBuilder();
        sb.append("SIZE ").append(board.getRows()).append(' ').append(board.getCols()).append('\n');
        for (Vehicle v : board.getVehicles()) {
            if (v.exited()) {
                continue;
            }
            sb.append("CAR ").append(v.id()).append(' ')
              .append(Coordinates.format(new Cell(v.row(), v.col()))).append(' ')
              .append(v.length()).append(' ')
              .append(v.orientation() == Orientation.HORIZONTAL ? 'H' : 'V').append(' ')
              .append(v.role().name());
            if (v.exit() != null) {
                sb.append(' ').append(v.exit().name());
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    /**
     * Writes a board to a level file.
     *
     * @param board the board
     * @param file  target path
     * @throws IOException if writing fails
     */
    public static void saveToFile(Board board, Path file) throws IOException {
        Files.writeString(file, toText(board));
    }
}
