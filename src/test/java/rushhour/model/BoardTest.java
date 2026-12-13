package rushhour.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class BoardTest {

    private static Vehicle car(char id, int row, int col, int len, Orientation o) {
        return new Vehicle(id, row, col, len, o, Role.NEUTRAL, null);
    }

    private static Vehicle hero(char id, Role role, int row, int col, int len, Orientation o, Direction exit) {
        return new Vehicle(id, row, col, len, o, role, exit);
    }

    // ---------- construction ----------

    @Test
    void sizeMustBeBetween1And26() {
        assertThrows(IllegalArgumentException.class, () -> new Board(0, 5));
        assertThrows(IllegalArgumentException.class, () -> new Board(5, 0));
        assertThrows(IllegalArgumentException.class, () -> new Board(27, 5));
        assertThrows(IllegalArgumentException.class, () -> new Board(5, 27));
        Board b = new Board(6, 12);
        assertEquals(6, b.getRows());
        assertEquals(12, b.getCols());
    }

    // ---------- adding / removing ----------

    @Test
    void addAndFindVehicle() {
        Board b = new Board(3, 3);
        b.addVehicle(car('C', 0, 0, 2, Orientation.HORIZONTAL));
        assertNotNull(b.getVehicle('C'));
        assertEquals('C', b.getVehicleAt(0, 1).id());
        assertNull(b.getVehicleAt(1, 1));
        assertNull(b.getVehicle('Z'));
    }

    @Test
    void overlapIsRejected() {
        Board b = new Board(3, 3);
        b.addVehicle(car('C', 0, 0, 2, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class, () -> b.addVehicle(car('D', 0, 1, 2, Orientation.VERTICAL)));
    }

    @Test
    void outsideTheGridIsRejected() {
        Board b = new Board(1, 6);
        assertThrows(IllegalArgumentException.class, () -> b.addVehicle(car('C', 0, 4, 3, Orientation.HORIZONTAL)));
        assertThrows(IllegalArgumentException.class, () -> b.addVehicle(car('C', 0, 0, 2, Orientation.VERTICAL)));
        assertThrows(IllegalArgumentException.class, () -> b.addVehicle(car('C', 0, -1, 2, Orientation.HORIZONTAL)));
    }

    @Test
    void duplicateIdIsRejected() {
        Board b = new Board(3, 3);
        b.addVehicle(car('C', 0, 0, 2, Orientation.HORIZONTAL));
        assertThrows(IllegalArgumentException.class, () -> b.addVehicle(car('C', 2, 0, 2, Orientation.HORIZONTAL)));
    }

    @Test
    void onlyOneHeroPerPlayer() {
        Board b = new Board(3, 5);
        b.addVehicle(hero('A', Role.HERO_A, 0, 0, 2, Orientation.HORIZONTAL, Direction.RIGHT));
        assertThrows(IllegalArgumentException.class,
                () -> b.addVehicle(hero('X', Role.HERO_A, 1, 0, 2, Orientation.HORIZONTAL, Direction.RIGHT)));
        assertFalse(b.hasBothHeroes());
        b.addVehicle(hero('B', Role.HERO_B, 1, 0, 2, Orientation.HORIZONTAL, Direction.LEFT));
        assertTrue(b.hasBothHeroes());
    }

    @Test
    void exitedVehicleCannotBeAdded() {
        Board b = new Board(1, 5);
        Vehicle gone = hero('A', Role.HERO_A, 0, 0, 2, Orientation.HORIZONTAL, Direction.RIGHT).asExited();
        assertThrows(IllegalArgumentException.class, () -> b.addVehicle(gone));
    }

    @Test
    void removeVehicle() {
        Board b = new Board(3, 3);
        b.addVehicle(car('C', 0, 0, 2, Orientation.HORIZONTAL));
        assertTrue(b.removeVehicle('C'));
        assertFalse(b.removeVehicle('C'));
        assertTrue(b.isFree(0, 0));
    }

    @Test
    void isFreeIsFalseOutsideAndOnCars() {
        Board b = new Board(2, 2);
        b.addVehicle(car('C', 0, 0, 2, Orientation.HORIZONTAL));
        assertFalse(b.isFree(0, 0));
        assertTrue(b.isFree(1, 0));
        assertFalse(b.isFree(-1, 0));
        assertFalse(b.isFree(0, 2));
    }

    // ---------- free steps and legal moves ----------

    @Test
    void freeStepsCountsEmptyCells() {
        Board b = new Board(1, 5);
        b.addVehicle(car('C', 0, 1, 2, Orientation.HORIZONTAL));
        assertEquals(2, b.freeSteps('C', Direction.RIGHT));
        assertEquals(1, b.freeSteps('C', Direction.LEFT));
        assertEquals(0, b.freeSteps('C', Direction.UP));   // wrong axis
        assertThrows(IllegalArgumentException.class, () -> b.freeSteps('Z', Direction.LEFT));
    }

    @Test
    void carsBlockEachOther() {
        Board b = new Board(2, 4);
        b.addVehicle(car('C', 0, 0, 2, Orientation.HORIZONTAL));
        b.addVehicle(car('D', 0, 3, 2, Orientation.VERTICAL));
        assertEquals(1, b.freeSteps('C', Direction.RIGHT));
        assertEquals(0, b.freeSteps('D', Direction.UP));
        assertEquals(0, b.freeSteps('D', Direction.DOWN));
    }

    @Test
    void longSlidesAreIncludedInLegalMoves() {
        Board b = new Board(1, 5);
        b.addVehicle(car('C', 0, 1, 2, Orientation.HORIZONTAL));
        List<Move> moves = b.legalMoves();
        assertEquals(3, moves.size());
        assertTrue(moves.contains(new Move('C', 1)));
        assertTrue(moves.contains(new Move('C', 2)));
        assertTrue(moves.contains(new Move('C', -1)));
    }

    @Test
    void fullyBlockedBoardHasNoMoves() {
        Board b = new Board(3, 3);
        b.addVehicle(car('V', 0, 0, 3, Orientation.VERTICAL));
        assertTrue(b.legalMoves().isEmpty());
    }

    @Test
    void vehiclesCannotJumpOverOthers() {
        Board b = new Board(1, 6);
        b.addVehicle(car('C', 0, 0, 2, Orientation.HORIZONTAL));
        b.addVehicle(car('D', 0, 3, 2, Orientation.HORIZONTAL));
        assertFalse(b.isLegal(new Move('C', 2)));
        assertTrue(b.isLegal(new Move('C', 1)));
    }

    // ---------- applying moves ----------

    @Test
    void applyMoveSlidesVehicle() {
        Board b = new Board(1, 5);
        b.addVehicle(car('C', 0, 0, 2, Orientation.HORIZONTAL));
        b.applyMove(new Move('C', 3));
        assertEquals(3, b.getVehicle('C').col());
        b.applyMove(new Move('C', -2));
        assertEquals(1, b.getVehicle('C').col());
    }

    @Test
    void verticalMoveWorks() {
        Board b = new Board(5, 1);
        b.addVehicle(car('C', 0, 0, 2, Orientation.VERTICAL));
        b.applyMove(new Move('C', 3));
        assertEquals(3, b.getVehicle('C').row());
    }

    @Test
    void illegalMovesAreRejectedAndBoardIsUnchanged() {
        Board b = new Board(1, 5);
        b.addVehicle(car('C', 0, 0, 2, Orientation.HORIZONTAL));
        Board before = b.copy();
        assertThrows(IllegalArgumentException.class, () -> b.applyMove(new Move('C', 4)));
        assertThrows(IllegalArgumentException.class, () -> b.applyMove(new Move('C', -1)));
        assertThrows(IllegalArgumentException.class, () -> b.applyMove(new Move('Z', 1)));
        assertEquals(before, b);
    }

    // ---------- exits and winning ----------

    @Test
    void heroWithClearPathCanExitRight() {
        Board b = new Board(1, 4);
        b.addVehicle(hero('A', Role.HERO_A, 0, 0, 2, Orientation.HORIZONTAL, Direction.RIGHT));
        assertTrue(b.canExit('A'));
        assertEquals(4, b.exitSteps('A'));
        assertEquals(3, b.legalMoves().size());           // +1, +2 and the exit move +4
        assertTrue(b.isLegal(new Move('A', 4)));
        assertNull(b.getWinner());
        b.applyMove(new Move('A', 4));
        assertTrue(b.getVehicle('A').exited());
        assertEquals(Role.HERO_A, b.getWinner());
        assertTrue(b.isFree(0, 0));
    }

    @Test
    void heroCanExitLeft() {
        Board b = new Board(1, 4);
        b.addVehicle(hero('B', Role.HERO_B, 0, 2, 2, Orientation.HORIZONTAL, Direction.LEFT));
        assertEquals(-4, b.exitSteps('B'));
        b.applyMove(new Move('B', -4));
        assertEquals(Role.HERO_B, b.getWinner());
    }

    @Test
    void heroCanExitDownAndUp() {
        Board down = new Board(4, 1);
        down.addVehicle(hero('A', Role.HERO_A, 0, 0, 2, Orientation.VERTICAL, Direction.DOWN));
        assertEquals(4, down.exitSteps('A'));
        Board up = new Board(4, 1);
        up.addVehicle(hero('B', Role.HERO_B, 2, 0, 2, Orientation.VERTICAL, Direction.UP));
        assertEquals(-4, up.exitSteps('B'));
        up.applyMove(new Move('B', -4));
        assertEquals(Role.HERO_B, up.getWinner());
    }

    @Test
    void heroAtTheEdgeCanLeaveImmediately() {
        Board b = new Board(1, 2);
        b.addVehicle(hero('A', Role.HERO_A, 0, 0, 2, Orientation.HORIZONTAL, Direction.RIGHT));
        assertEquals(List.of(new Move('A', 2)), b.legalMoves());
    }

    @Test
    void blockedHeroCannotExit() {
        Board b = new Board(2, 4);
        b.addVehicle(hero('A', Role.HERO_A, 0, 0, 2, Orientation.HORIZONTAL, Direction.RIGHT));
        b.addVehicle(car('V', 0, 3, 2, Orientation.VERTICAL));
        assertFalse(b.canExit('A'));
        assertThrows(IllegalStateException.class, () -> b.exitSteps('A'));
        assertEquals(List.of(new Move('A', 1)), b.legalMoves());
    }

    @Test
    void neutralCarsAndUnknownIdsCannotExit() {
        Board b = new Board(1, 4);
        b.addVehicle(car('C', 0, 0, 2, Orientation.HORIZONTAL));
        assertFalse(b.canExit('C'));
        assertFalse(b.canExit('Z'));
    }

    @Test
    void heroWithoutPathMovingTowardsExitIsNotAWin() {
        Board b = new Board(1, 6);
        b.addVehicle(hero('A', Role.HERO_A, 0, 0, 2, Orientation.HORIZONTAL, Direction.RIGHT));
        b.applyMove(new Move('A', 4));      // slides to the right edge but still on the board
        assertNull(b.getWinner());
        assertFalse(b.getVehicle('A').exited());
    }

    // ---------- copy, states, equality, printing ----------

    @Test
    void copyIsIndependent() {
        Board b = new Board(1, 5);
        b.addVehicle(car('C', 0, 0, 2, Orientation.HORIZONTAL));
        Board c = b.copy();
        assertEquals(b, c);
        c.applyMove(new Move('C', 1));
        assertNotEquals(b, c);
        assertEquals(0, b.getVehicle('C').col());
        assertEquals(b.hashCode(), b.copy().hashCode());
    }

    @Test
    void nextStatesMatchLegalMoves() {
        Board b = new Board(1, 5);
        b.addVehicle(car('C', 0, 1, 2, Orientation.HORIZONTAL));
        List<Board> states = b.nextStates();
        assertEquals(b.legalMoves().size(), states.size());
        for (Board s : states) {
            assertNotEquals(b, s);
        }
        assertEquals(states.size(), states.stream().distinct().count());   // all different
    }

    @Test
    void toStringShowsGrid() {
        Board b = new Board(2, 3);
        b.addVehicle(car('C', 0, 0, 2, Orientation.HORIZONTAL));
        String[] lines = b.toString().split("\n");
        assertEquals("a b c", lines[0].trim());
        assertEquals("1  C C .", lines[1].trim());
        assertEquals("2  . . .", lines[2].trim());
    }
}
