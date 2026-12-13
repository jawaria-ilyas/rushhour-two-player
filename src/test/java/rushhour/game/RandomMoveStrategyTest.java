package rushhour.game;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;
import rushhour.model.*;

class RandomMoveStrategyTest {

    private Board threeMoveBoard() {
        Board b = new Board(1, 5);
        b.addVehicle(new Vehicle('C', 0, 1, 2, Orientation.HORIZONTAL, Role.NEUTRAL, null));
        return b;   // moves: +1, +2, -1
    }

    @Test
    void chosenMoveIsAlwaysLegal() {
        Board b = BoardFactoryHolder.defaultBoard();
        RandomMoveStrategy s = new RandomMoveStrategy(new Random(1));
        for (int i = 0; i < 200; i++) {
            Optional<Move> m = s.chooseMove(b);
            assertTrue(m.isPresent());
            assertTrue(b.isLegal(m.get()));
        }
    }

    @Test
    void noMovesGivesEmpty() {
        Board b = new Board(3, 3);
        b.addVehicle(new Vehicle('V', 0, 0, 3, Orientation.VERTICAL, Role.NEUTRAL, null));
        assertTrue(new RandomMoveStrategy(new Random()).chooseMove(b).isEmpty());
    }

    @Test
    void choicesAreRoughlyUniform() {
        Board b = threeMoveBoard();
        RandomMoveStrategy s = new RandomMoveStrategy(new Random(7));
        Map<Move, Integer> counts = new HashMap<>();
        for (int i = 0; i < 3000; i++) {
            counts.merge(s.chooseMove(b).get(), 1, Integer::sum);
        }
        assertEquals(3, counts.size());
        for (int c : counts.values()) {
            assertTrue(c > 800 && c < 1200, "count was " + c);   // expected 1000 each
        }
    }

    @Test
    void sameSeedGivesSameChoices() {
        Board b = threeMoveBoard();
        RandomMoveStrategy s1 = new RandomMoveStrategy(new Random(5));
        RandomMoveStrategy s2 = new RandomMoveStrategy(new Random(5));
        for (int i = 0; i < 20; i++) {
            assertEquals(s1.chooseMove(b), s2.chooseMove(b));
        }
    }

    /** Tiny helper so this test does not depend on the io package details. */
    private static final class BoardFactoryHolder {
        static Board defaultBoard() {
            return rushhour.io.BoardFactory.defaultBoard();
        }
    }
}
