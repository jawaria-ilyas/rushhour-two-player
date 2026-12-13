package rushhour.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class VehicleTest {

    private Vehicle neutral(int row, int col, int len, Orientation o) {
        return new Vehicle('C', row, col, len, o, Role.NEUTRAL, null);
    }

    @Test
    void horizontalCellsGoRight() {
        assertEquals(List.of(new Cell(1, 2), new Cell(1, 3), new Cell(1, 4)),
                neutral(1, 2, 3, Orientation.HORIZONTAL).cells());
    }

    @Test
    void verticalCellsGoDown() {
        assertEquals(List.of(new Cell(0, 5), new Cell(1, 5)),
                neutral(0, 5, 2, Orientation.VERTICAL).cells());
    }

    @Test
    void movedHorizontalChangesOnlyColumn() {
        Vehicle v = neutral(1, 2, 2, Orientation.HORIZONTAL).moved(2);
        assertEquals(1, v.row());
        assertEquals(4, v.col());
    }

    @Test
    void movedVerticalNegativeGoesUp() {
        Vehicle v = neutral(3, 2, 2, Orientation.VERTICAL).moved(-1);
        assertEquals(2, v.row());
        assertEquals(2, v.col());
    }

    @Test
    void movedDoesNotChangeOriginal() {
        Vehicle v = neutral(0, 0, 2, Orientation.HORIZONTAL);
        v.moved(3);
        assertEquals(0, v.col());
    }

    @Test
    void lengthOneIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> neutral(0, 0, 1, Orientation.HORIZONTAL));
    }

    @Test
    void badIdsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle('.', 0, 0, 2, Orientation.HORIZONTAL, Role.NEUTRAL, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle(' ', 0, 0, 2, Orientation.HORIZONTAL, Role.NEUTRAL, null));
    }

    @Test
    void heroNeedsExit() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL, Role.HERO_A, null));
    }

    @Test
    void heroExitMustBeOnItsAxis() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL, Role.HERO_A, Direction.UP));
    }

    @Test
    void neutralCannotHaveExit() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle('C', 0, 0, 2, Orientation.HORIZONTAL, Role.NEUTRAL, Direction.LEFT));
    }

    @Test
    void exitedVehicleHasNoCells() {
        Vehicle v = new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL, Role.HERO_A, Direction.RIGHT).asExited();
        assertTrue(v.exited());
        assertTrue(v.cells().isEmpty());
    }

    @Test
    void isHeroOnlyForHeroRoles() {
        assertTrue(new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL, Role.HERO_A, Direction.RIGHT).isHero());
        assertFalse(neutral(0, 0, 2, Orientation.HORIZONTAL).isHero());
    }
}
