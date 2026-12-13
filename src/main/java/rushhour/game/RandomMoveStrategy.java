package rushhour.game;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import rushhour.model.Board;
import rushhour.model.Move;

/**
 * The machine opponent: picks one of all legal moves with equal probability.
 * Every legal move leads to a different board state, so choosing a move uniformly
 * is the same as choosing a reachable state uniformly.
 */
public class RandomMoveStrategy implements MoveStrategy {

    private final Random random;

    /**
     * Creates the strategy.
     *
     * @param random the random number generator (give a seeded one in tests to get repeatable results)
     */
    public RandomMoveStrategy(Random random) {
        this.random = random;
    }

    /**
     * Picks a random legal move.
     *
     * @param board the current board
     * @return a uniformly chosen move, or empty if there are no moves
     */
    @Override
    public Optional<Move> chooseMove(Board board) {
        List<Move> moves = board.legalMoves();
        if (moves.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(moves.get(random.nextInt(moves.size())));
    }
}
