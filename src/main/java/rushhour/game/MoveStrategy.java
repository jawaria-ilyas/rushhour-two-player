package rushhour.game;

import java.util.Optional;
import rushhour.model.Board;
import rushhour.model.Move;

/**
 * STRATEGY pattern: "how does the machine pick its move?" is hidden behind this interface.
 * Today we only have a random strategy, but a smarter one could be plugged in
 * without changing the Game class.
 */
public interface MoveStrategy {

    /**
     * Chooses a move for the machine.
     *
     * @param board the current board (do not modify it)
     * @return the chosen move, or empty if there is no legal move
     */
    Optional<Move> chooseMove(Board board);
}
