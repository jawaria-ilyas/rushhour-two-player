package rushhour.ui;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import rushhour.io.BoardFactory;
import rushhour.model.*;

class MoveParserTest {

    private final Board board = BoardFactory.defaultBoard();

    @Test
    void parsesDirectionsIntoSignedSteps() {
        assertEquals(new Move('C', 2), MoveParser.parse(board, "C", "down", "2"));
        assertEquals(new Move('C', -1), MoveParser.parse(board, "C", "up", "1"));
        assertEquals(new Move('F', 3), MoveParser.parse(board, "F", "right", "3"));
        assertEquals(new Move('F', -1), MoveParser.parse(board, "F", "LEFT", "1"));
    }

    @Test
    void rejectsWrongAxisUnknownVehicleAndBadNumbers() {
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(board, "C", "left", "1"));
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(board, "Z", "left", "1"));
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(board, "CC", "up", "1"));
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(board, "C", "up", "x"));
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(board, "C", "up", "0"));
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(board, "C", "up", "-2"));
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(board, "C", "sideways", "1"));
    }

    @Test
    void outWorksOnlyForAHeroWithAClearPathThroughItsExit() {
        Board clear = new Board(1, 4);
        clear.addVehicle(new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL, Role.HERO_A, Direction.RIGHT));
        assertEquals(new Move('A', 4), MoveParser.parse(clear, "A", "right", "out"));
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(clear, "A", "left", "out"));
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(board, "A", "right", "out")); // blocked
        assertThrows(IllegalArgumentException.class, () -> MoveParser.parse(board, "F", "right", "out")); // neutral
    }

    @Test
    void formatsMovesAsText() {
        assertEquals("C down 2", MoveParser.format(board, new Move('C', 2)));
        assertEquals("F left 1", MoveParser.format(board, new Move('F', -1)));
        Board clear = new Board(1, 4);
        clear.addVehicle(new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL, Role.HERO_A, Direction.RIGHT));
        assertEquals("A right out", MoveParser.format(clear, new Move('A', 4)));
        assertEquals("A right 1", MoveParser.format(clear, new Move('A', 1)));
    }
}
