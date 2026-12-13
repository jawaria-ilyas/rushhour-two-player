package rushhour.game;

import java.util.Optional;
import java.util.logging.Logger;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Role;

/**
 * One game: keeps the board, whose turn it is and who won.
 * Human = HERO_A and always starts. Machine = HERO_B.
 * Every move is written to the log.
 */
public class Game {

    private static final Logger LOG = Logger.getLogger(Game.class.getName());

    private final Board board;
    private final MoveStrategy machine;
    private Role turn = Role.HERO_A;
    private Role winner;
    private int moveCount;

    /**
     * Starts a game on a copy of the given board.
     *
     * @param start   the start position (must contain both hero cars)
     * @param machine how the machine chooses moves
     * @throws IllegalArgumentException if a hero car is missing
     */
    public Game(Board start, MoveStrategy machine) {
        if (!start.hasBothHeroes()) {
            throw new IllegalArgumentException("The board needs both hero cars (A and B) to play");
        }
        this.board = start.copy();
        this.machine = machine;
        LOG.info("New game started on a " + board.getRows() + "x" + board.getCols() + " board");
    }

    /** @return a copy of the current board (changing it does not affect the game) */
    public Board getBoard() {
        return board.copy();
    }

    /** @return HERO_A (human) or HERO_B (machine) - the player who must move now */
    public Role getTurn() {
        return turn;
    }

    /** @return true if it is the human's turn */
    public boolean isHumansTurn() {
        return turn == Role.HERO_A;
    }

    /** @return the winner, or null if nobody has won (yet) */
    public Role getWinner() {
        return winner;
    }

    /** @return how many moves have been played */
    public int getMoveCount() {
        return moveCount;
    }

    /** @return true if no vehicle can move at all and nobody has won (a draw) */
    public boolean isDraw() {
        return winner == null && board.legalMoves().isEmpty();
    }

    /** @return true if somebody won or the game is a draw */
    public boolean isOver() {
        return winner != null || isDraw();
    }

    /**
     * The human plays a move.
     *
     * @param move the move
     * @throws IllegalStateException    if the game is over or it is not the human's turn
     * @throws IllegalArgumentException if the move is illegal
     */
    public void humanMove(Move move) {
        if (isOver()) {
            throw new IllegalStateException("The game is over");
        }
        if (!isHumansTurn()) {
            throw new IllegalStateException("It is not the human's turn");
        }
        play(move, "Human");
    }

    /**
     * The machine plays a move chosen by its strategy.
     *
     * @return the move that was played
     * @throws IllegalStateException if the game is over or it is not the machine's turn
     */
    public Optional<Move> machineMove() {
        if (isOver()) {
            throw new IllegalStateException("The game is over");
        }
        if (isHumansTurn()) {
            throw new IllegalStateException("It is not the machine's turn");
        }
        Optional<Move> chosen = machine.chooseMove(board);
        chosen.ifPresent(m -> play(m, "Machine"));
        return chosen;
    }

    /**
     * Applies a move, records it in the game log,
     * and updates the winner or the next player's turn.
     *
     * @param move the move to apply
     * @param who the name of the player making the move
     */

    private void play(Move move, String who) {
        board.applyMove(move);
        moveCount++;
        LOG.info(who + " move #" + moveCount + ": " + move);
        winner = board.getWinner();
        if (winner != null) {
            LOG.info("Game over after " + moveCount + " moves. Winner: " + winner);
        } else {
            turn = turn.opponent();
        }
    }
}
