package rushhour.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A vehicle: a 1-dimensional piece of length L with a fixed orientation.
 * Vehicles are immutable: "moving" one creates a new Vehicle object.
 *
 * @param id          one visible character, e.g. 'A'
 * @param row         row of the top/left cell (0-based)
 * @param col         column of the top/left cell (0-based)
 * @param length      number of cells (2 or more)
 * @param orientation HORIZONTAL or VERTICAL, never changes
 * @param role        NEUTRAL, HERO_A or HERO_B
 * @param exit        exit direction for hero cars, null for neutral cars
 * @param exited      true once a hero car has left the grid
 */
public record Vehicle(char id, int row, int col, int length, Orientation orientation,
                      Role role, Direction exit, boolean exited) {

    /**
     * Checks that the vehicle makes sense.
     *
     * @throws IllegalArgumentException for a bad id, length, or exit
     */
    public Vehicle {
        if (Character.isWhitespace(id) || id == '.') {
            throw new IllegalArgumentException("Vehicle id must be a visible character other than '.'");
        }
        if (length < 2) {
            throw new IllegalArgumentException("Vehicle length must be at least 2");
        }
        Objects.requireNonNull(orientation, "orientation");
        Objects.requireNonNull(role, "role");
        if (role.isHero()) {
            if (exit == null) {
                throw new IllegalArgumentException("A hero car needs an exit direction");
            }
            if (exit.orientation() != orientation) {
                throw new IllegalArgumentException("Exit direction must be along the car's axis");
            }
        } else if (exit != null) {
            throw new IllegalArgumentException("A neutral car cannot have an exit");
        }
    }

    /**
     * Creates a vehicle that is still on the board.
     *
     * @param id          vehicle id
     * @param row         top row
     * @param col         left column
     * @param length      length
     * @param orientation axis
     * @param role        role
     * @param exit        exit (hero cars only)
     */
    public Vehicle(char id, int row, int col, int length, Orientation orientation, Role role, Direction exit) {
        this(id, row, col, length, orientation, role, exit, false);
    }

    /** @return true if this is hero car A or B */
    public boolean isHero() {
        return role.isHero();
    }

    /** @return the cells covered by this vehicle (empty list if it already exited) */
    public List<Cell> cells() {
        List<Cell> result = new ArrayList<>();
        if (exited) {
            return result;
        }
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                result.add(new Cell(row, col + i));
            } else {
                result.add(new Cell(row + i, col));
            }
        }
        return result;
    }

    /**
     * A copy of this vehicle shifted along its axis.
     *
     * @param steps positive = right/down, negative = left/up
     * @return the moved copy (this object is not changed)
     */
    public Vehicle moved(int steps) {
        if (orientation == Orientation.HORIZONTAL) {
            return new Vehicle(id, row, col + steps, length, orientation, role, exit, exited);
        }
        return new Vehicle(id, row + steps, col, length, orientation, role, exit, exited);
    }

    /** @return a copy of this vehicle marked as having left the grid */
    public Vehicle asExited() {
        return new Vehicle(id, row, col, length, orientation, role, exit, true);
    }
}
