package rushhour.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The N x M board and ALL the rules of the game (what is a legal move, who has won).
 * This class does not print or read anything, so it is easy to test.
 */
public class Board {

    /** Largest allowed size, because columns are letters a..z. */
    public static final int MAX_SIZE = 26;

    private final int rows;
    private final int cols;
    private final Map<Character, Vehicle> vehicles = new LinkedHashMap<>();

    /**
     * Creates an empty board.
     *
     * @param rows number of rows (1..26)
     * @param cols number of columns (1..26)
     * @throws IllegalArgumentException if a size is outside 1..26
     */
    public Board(int rows, int cols) {
        if (rows < 1 || cols < 1 || rows > MAX_SIZE || cols > MAX_SIZE) {
            throw new IllegalArgumentException("Board size must be between 1 and " + MAX_SIZE);
        }
        this.rows = rows;
        this.cols = cols;
    }

    /** @return number of rows (N) */
    public int getRows() {
        return rows;
    }

    /** @return number of columns (M) */
    public int getCols() {
        return cols;
    }

    /** @return a read-only view of all vehicles (including exited ones) */
    public Collection<Vehicle> getVehicles() {
        return Collections.unmodifiableCollection(vehicles.values());
    }

    /**
     * Finds a vehicle by id.
     *
     * @param id vehicle id
     * @return the vehicle or null if there is none
     */
    public Vehicle getVehicle(char id) {
        return vehicles.get(id);
    }

    /**
     * Finds the hero car of a player.
     *
     * @param role HERO_A or HERO_B
     * @return the hero car or null if the board has none
     */
    public Vehicle getHero(Role role) {
        for (Vehicle v : vehicles.values()) {
            if (v.role() == role) {
                return v;
            }
        }
        return null;
    }

    /** @return true if both hero cars are on the board (needed to play) */
    public boolean hasBothHeroes() {
        return getHero(Role.HERO_A) != null && getHero(Role.HERO_B) != null;
    }

    /**
     * Is the given square inside the grid?
     *
     * @param row row index
     * @param col column index
     * @return true if inside
     */
    public boolean isInside(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    /**
     * Which vehicle covers a square?
     *
     * @param row row index
     * @param col column index
     * @return the vehicle or null if the square is empty or outside
     */
    public Vehicle getVehicleAt(int row, int col) {
        for (Vehicle v : vehicles.values()) {
            for (Cell c : v.cells()) {
                if (c.row() == row && c.col() == col) {
                    return v;
                }
            }
        }
        return null;
    }

    /**
     * Is the square inside the grid and empty?
     *
     * @param row row index
     * @param col column index
     * @return true if free
     */
    public boolean isFree(int row, int col) {
        return isInside(row, col) && getVehicleAt(row, col) == null;
    }

    /**
     * Puts a vehicle on the board (used by the editor, file loader and database loader).
     *
     * @param v the vehicle
     * @throws IllegalArgumentException if the id is used, the car sticks out of the grid,
     *                                  overlaps another car, or that hero already exists
     */
    public void addVehicle(Vehicle v) {
        if (v.exited()) {
            throw new IllegalArgumentException("Cannot add a vehicle that has already exited");
        }
        if (vehicles.containsKey(v.id())) {
            throw new IllegalArgumentException("Id '" + v.id() + "' is already used");
        }
        if (v.isHero() && getHero(v.role()) != null) {
            throw new IllegalArgumentException("The board already has " + v.role());
        }
        for (Cell c : v.cells()) {
            if (!isInside(c.row(), c.col())) {
                throw new IllegalArgumentException("Vehicle '" + v.id() + "' is not fully inside the board");
            }
            if (getVehicleAt(c.row(), c.col()) != null) {
                throw new IllegalArgumentException("Vehicle '" + v.id() + "' overlaps another vehicle");
            }
        }
        vehicles.put(v.id(), v);
    }

    /**
     * Takes a vehicle off the board (editor).
     *
     * @param id vehicle id
     * @return true if a vehicle was removed
     */
    public boolean removeVehicle(char id) {
        return vehicles.remove(id) != null;
    }

    /**
     * How many empty cells are in front of a vehicle in the given direction?
     *
     * @param id  vehicle id
     * @param dir direction to look in
     * @return the number of cells it could slide (0 if the direction is not along its axis)
     * @throws IllegalArgumentException if there is no such vehicle
     */
    public int freeSteps(char id, Direction dir) {
        Vehicle v = requireVehicle(id);
        if (v.exited() || dir.orientation() != v.orientation()) {
            return 0;
        }
        int r;
        int c;
        if (dir == Direction.RIGHT) {
            r = v.row();
            c = v.col() + v.length() - 1;
        } else if (dir == Direction.DOWN) {
            r = v.row() + v.length() - 1;
            c = v.col();
        } else {
            r = v.row();
            c = v.col();
        }
        int count = 0;
        while (isFree(r + dir.dRow() * (count + 1), c + dir.dCol() * (count + 1))) {
            count++;
        }
        return count;
    }

    /**
     * How many cells lie between the vehicle and the grid edge in a direction?
     *
     * @param v   the vehicle
     * @param dir the direction
     * @return number of cells up to the edge
     */
    private int cellsToEdge(Vehicle v, Direction dir) {
        switch (dir) {
            case RIGHT: return cols - v.col() - v.length();
            case LEFT: return v.col();
            case DOWN: return rows - v.row() - v.length();
            default: return v.row();
        }
    }

    /**
     * Can this hero car slide out of the grid right now (empty path all the way to its exit)?
     *
     * @param id vehicle id
     * @return true if it is a hero car on the board with a clear path to its exit
     */
    public boolean canExit(char id) {
        Vehicle v = vehicles.get(id);
        if (v == null || !v.isHero() || v.exited()) {
            return false;
        }
        return freeSteps(id, v.exit()) == cellsToEdge(v, v.exit());
    }

    /**
     * The number of steps that takes a hero car completely out of the grid.
     *
     * @param id vehicle id
     * @return the (signed) number of steps
     * @throws IllegalStateException if the car cannot exit now
     */
    public int exitSteps(char id) {
        if (!canExit(id)) {
            throw new IllegalStateException("Vehicle '" + id + "' cannot exit now");
        }
        Vehicle v = vehicles.get(id);
        switch (v.exit()) {
            case RIGHT: return cols - v.col();
            case LEFT: return -(v.col() + v.length());
            case DOWN: return rows - v.row();
            default: return -(v.row() + v.length());
        }
    }

    /**
     * All legal moves of either player. This is the "state space generator":
     * every legal move leads to exactly one new board state.
     * Includes long slides and the final "slide out" move of a hero car.
     *
     * @return the list of legal moves (may be empty)
     */
    public List<Move> legalMoves() {
        List<Move> moves = new ArrayList<>();
        for (Vehicle v : vehicles.values()) {
            if (v.exited()) {
                continue;
            }
            int forward = freeSteps(v.id(), v.orientation().positive());
            int backward = freeSteps(v.id(), v.orientation().negative());
            for (int k = 1; k <= forward; k++) {
                moves.add(new Move(v.id(), k));
            }
            for (int k = 1; k <= backward; k++) {
                moves.add(new Move(v.id(), -k));
            }
            if (canExit(v.id())) {
                moves.add(new Move(v.id(), exitSteps(v.id())));
            }
        }
        return moves;
    }

    /**
     * Is this move allowed on the current board?
     *
     * @param move the move
     * @return true if legal
     */
    public boolean isLegal(Move move) {
        return legalMoves().contains(move);
    }

    /**
     * Performs a move on this board.
     *
     * @param move the move
     * @throws IllegalArgumentException if the move is not legal
     */
    public void applyMove(Move move) {
        Vehicle v = vehicles.get(move.vehicleId());
        if (v == null || !isLegal(move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        if (canExit(v.id()) && move.steps() == exitSteps(v.id())) {
            vehicles.put(v.id(), v.asExited());
        } else {
            vehicles.put(v.id(), v.moved(move.steps()));
        }
    }

    /**
     * Every board reachable with one legal move (the machine's state space).
     *
     * @return list of new boards, one per legal move, same order as {@link #legalMoves()}
     */
    public List<Board> nextStates() {
        List<Board> states = new ArrayList<>();
        for (Move m : legalMoves()) {
            Board next = copy();
            next.applyMove(m);
            states.add(next);
        }
        return states;
    }

    /**
     * Who has won? A player wins when their hero car has left the grid.
     *
     * @return HERO_A or HERO_B, or null if nobody has won yet
     */
    public Role getWinner() {
        for (Vehicle v : vehicles.values()) {
            if (v.isHero() && v.exited()) {
                return v.role();
            }
        }
        return null;
    }

    /** @return an independent copy of this board (vehicles are immutable, so they are shared safely) */
    public Board copy() {
        Board b = new Board(rows, cols);
        b.vehicles.putAll(vehicles);
        return b;
    }

    /**
     * Finds a vehicle on the board using its ID.
     *
     * @param id the ID of the vehicle
     * @return the vehicle with the given ID
     * @throws IllegalArgumentException if no vehicle with that ID exists
     */

    private Vehicle requireVehicle(char id) {
        Vehicle v = vehicles.get(id);
        if (v == null) {
            throw new IllegalArgumentException("No vehicle with id '" + id + "'");
        }
        return v;
    }

    /** @return two boards are equal when size and vehicles are the same */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Board)) {
            return false;
        }
        Board other = (Board) o;
        return rows == other.rows && cols == other.cols && vehicles.equals(other.vehicles);
    }

    /** @return hash code matching {@link #equals(Object)} */
    @Override
    public int hashCode() {
        return 31 * (31 * rows + cols) + vehicles.hashCode();
    }

    /** @return a text picture of the board with column letters and row numbers */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("    ");
        for (int c = 0; c < cols; c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append('\n');
        for (int r = 0; r < rows; r++) {
            sb.append(String.format("%2d  ", r + 1));
            for (int c = 0; c < cols; c++) {
                Vehicle v = getVehicleAt(r, c);
                sb.append(v == null ? '.' : v.id()).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
