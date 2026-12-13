package rushhour.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EnumsAndCoordinatesTest {

    @Test
    void directionParse() {
        assertEquals(Direction.LEFT, Direction.parse("left"));
        assertEquals(Direction.RIGHT, Direction.parse("R"));
        assertEquals(Direction.UP, Direction.parse(" Up "));
        assertEquals(Direction.DOWN, Direction.parse("d"));
        assertThrows(IllegalArgumentException.class, () -> Direction.parse("sideways"));
        assertThrows(IllegalArgumentException.class, () -> Direction.parse(null));
    }

    @Test
    void directionProperties() {
        assertEquals(1, Direction.RIGHT.sign());
        assertEquals(1, Direction.DOWN.sign());
        assertEquals(-1, Direction.LEFT.sign());
        assertEquals(-1, Direction.UP.sign());
        assertEquals(Orientation.HORIZONTAL, Direction.LEFT.orientation());
        assertEquals(Orientation.VERTICAL, Direction.UP.orientation());
    }

    @Test
    void defaultExits() {
        assertEquals(Direction.RIGHT, Direction.defaultExit(Role.HERO_A, Orientation.HORIZONTAL));
        assertEquals(Direction.DOWN, Direction.defaultExit(Role.HERO_A, Orientation.VERTICAL));
        assertEquals(Direction.LEFT, Direction.defaultExit(Role.HERO_B, Orientation.HORIZONTAL));
        assertEquals(Direction.UP, Direction.defaultExit(Role.HERO_B, Orientation.VERTICAL));
        assertNull(Direction.defaultExit(Role.NEUTRAL, Orientation.HORIZONTAL));
    }

    @Test
    void orientationParseAndDirections() {
        assertEquals(Orientation.HORIZONTAL, Orientation.parse("h"));
        assertEquals(Orientation.VERTICAL, Orientation.parse("Vertical"));
        assertThrows(IllegalArgumentException.class, () -> Orientation.parse("x"));
        assertEquals(Direction.RIGHT, Orientation.HORIZONTAL.positive());
        assertEquals(Direction.LEFT, Orientation.HORIZONTAL.negative());
        assertEquals(Direction.DOWN, Orientation.VERTICAL.positive());
        assertEquals(Direction.UP, Orientation.VERTICAL.negative());
    }

    @Test
    void roleParseAndOpponent() {
        assertEquals(Role.HERO_A, Role.parse("A"));
        assertEquals(Role.HERO_B, Role.parse("hero_b"));
        assertEquals(Role.NEUTRAL, Role.parse("n"));
        assertThrows(IllegalArgumentException.class, () -> Role.parse("z"));
        assertEquals(Role.HERO_B, Role.HERO_A.opponent());
        assertEquals(Role.HERO_A, Role.HERO_B.opponent());
        assertThrows(IllegalStateException.class, Role.NEUTRAL::opponent);
        assertFalse(Role.NEUTRAL.isHero());
    }

    @Test
    void moveRejectsZeroSteps() {
        assertThrows(IllegalArgumentException.class, () -> new Move('A', 0));
        assertEquals("A:+2", new Move('A', 2).toString());
        assertEquals("A:-1", new Move('A', -1).toString());
    }

    @Test
    void coordinatesParse() {
        assertEquals(new Cell(0, 0), Coordinates.parse("a1"));
        assertEquals(new Cell(2, 2), Coordinates.parse("c3"));
        assertEquals(new Cell(5, 11), Coordinates.parse("L6"));
    }

    @Test
    void coordinatesFormat() {
        assertEquals("l6", Coordinates.format(new Cell(5, 11)));
        assertEquals("a1", Coordinates.format(new Cell(0, 0)));
    }

    @Test
    void coordinatesRejectBadText() {
        for (String bad : new String[]{"", "a", "3c", "a0", "ab", "a-1", " "}) {
            assertThrows(IllegalArgumentException.class, () -> Coordinates.parse(bad), bad);
        }
        assertThrows(IllegalArgumentException.class, () -> Coordinates.parse(null));
    }
}
