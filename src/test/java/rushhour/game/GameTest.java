package rushhour.game;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rushhour.model.*;

class GameTest {

    /** 2x5 board: A in row 1 (exit right), B in row 2 (exit left). */
    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board(2, 5);
        board.addVehicle(new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL, Role.HERO_A, Direction.RIGHT));
        board.addVehicle(new Vehicle('B', 1, 3, 2, Orientation.HORIZONTAL, Role.HERO_B, Direction.LEFT));
    }

    private static MoveStrategy fixed(Move m) {
        return b -> Optional.of(m);
    }

    @Test
    void humanStarts() {
        Game g = new Game(board, fixed(new Move('B', -1)));
        assertTrue(g.isHumansTurn());
        assertEquals(Role.HERO_A, g.getTurn());
        assertEquals(0, g.getMoveCount());
        assertFalse(g.isOver());
        assertNull(g.getWinner());
    }

    @Test
    void turnsAlternate() {
        Game g = new Game(board, fixed(new Move('B', -1)));
        g.humanMove(new Move('A', 1));
        assertEquals(Role.HERO_B, g.getTurn());
        assertEquals(1, g.getMoveCount());
        Optional<Move> played = g.machineMove();
        assertEquals(Optional.of(new Move('B', -1)), played);
        assertTrue(g.isHumansTurn());
        assertEquals(2, g.getMoveCount());
    }

    @Test
    void humanCannotPlayTwiceInARow() {
        Game g = new Game(board, fixed(new Move('B', -1)));
        g.humanMove(new Move('A', 1));
        assertThrows(IllegalStateException.class, () -> g.humanMove(new Move('A', 1)));
    }

    @Test
    void machineCannotPlayOnHumansTurn() {
        Game g = new Game(board, fixed(new Move('B', -1)));
        assertThrows(IllegalStateException.class, g::machineMove);
    }

    @Test
    void illegalHumanMoveChangesNothing() {
        Game g = new Game(board, fixed(new Move('B', -1)));
        assertThrows(IllegalArgumentException.class, () -> g.humanMove(new Move('A', 9)));
        assertTrue(g.isHumansTurn());
        assertEquals(0, g.getMoveCount());
    }

    @Test
    void humanCanMoveTheOpponentsCarOrNeutralCars() {
        Game g = new Game(board, fixed(new Move('B', -1)));
        g.humanMove(new Move('B', -1));       // opponent's hero car, not exiting
        assertEquals(2, g.getBoard().getVehicle('B').col());
    }

    @Test
    void humanWinsByLeavingThroughHisExit() {
        Game g = new Game(board, fixed(new Move('B', -1)));
        g.humanMove(new Move('A', 5));
        assertTrue(g.isOver());
        assertEquals(Role.HERO_A, g.getWinner());
        assertThrows(IllegalStateException.class, () -> g.humanMove(new Move('B', -1)));
    }

    @Test
    void machineWinsByLeavingThroughItsExit() {
        Game g = new Game(board, fixed(new Move('B', -5)));
        g.humanMove(new Move('A', 1));
        g.machineMove();
        assertTrue(g.isOver());
        assertEquals(Role.HERO_B, g.getWinner());
        assertThrows(IllegalStateException.class, g::machineMove);
    }

    @Test
    void humanPushingOpponentsHeroOutGivesTheOpponentTheWin() {
        Game g = new Game(board, fixed(new Move('B', -1)));
        g.humanMove(new Move('B', -5));
        assertEquals(Role.HERO_B, g.getWinner());
    }

    @Test
    void drawWhenNobodyCanMove() {
        Board stuck = new Board(3, 4);
        stuck.addVehicle(new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL, Role.HERO_A, Direction.RIGHT));
        stuck.addVehicle(new Vehicle('B', 2, 0, 2, Orientation.HORIZONTAL, Role.HERO_B, Direction.RIGHT));
        stuck.addVehicle(new Vehicle('C', 0, 2, 3, Orientation.VERTICAL, Role.NEUTRAL, null));
        Game g = new Game(stuck, fixed(new Move('B', 1)));
        assertTrue(g.isDraw());
        assertTrue(g.isOver());
        assertNull(g.getWinner());
        assertThrows(IllegalStateException.class, () -> g.humanMove(new Move('A', 1)));
    }

    @Test
    void gameNeedsBothHeroes() {
        Board onlyA = new Board(1, 5);
        onlyA.addVehicle(new Vehicle('A', 0, 0, 2, Orientation.HORIZONTAL, Role.HERO_A, Direction.RIGHT));
        assertThrows(IllegalArgumentException.class, () -> new Game(onlyA, fixed(new Move('A', 1))));
    }

    @Test
    void gameWorksOnACopy() {
        Game g = new Game(board, fixed(new Move('B', -1)));
        board.removeVehicle('A');                                  // change the original
        assertNotNull(g.getBoard().getVehicle('A'));
        g.getBoard().removeVehicle('A');                           // change the returned copy
        assertNotNull(g.getBoard().getVehicle('A'));
    }

    @Test
    void randomPlayAlwaysEndsWithAWinner() {
        for (int seed = 0; seed < 20; seed++) {
            Random rnd = new Random(seed);
            Game g = new Game(board, new RandomMoveStrategy(rnd));
            int guard = 0;
            while (!g.isOver() && guard++ < 100000) {
                if (g.isHumansTurn()) {
                    List<Move> moves = g.getBoard().legalMoves();
                    g.humanMove(moves.get(rnd.nextInt(moves.size())));
                } else {
                    g.machineMove();
                }
            }
            assertTrue(g.isOver());
            assertNotNull(g.getWinner());
        }
    }
}
