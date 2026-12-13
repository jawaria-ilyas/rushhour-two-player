package rushhour.db;

import java.util.List;
import java.util.Optional;
import rushhour.model.Board;

/**
 * REPOSITORY pattern: the rest of the program saves/loads boards through this interface
 * and does not know that SQL is used behind it.
 */
public interface BoardRepository extends AutoCloseable {

    /**
     * Saves a board under a name (replaces an older board with the same name).
     *
     * @param name  the name
     * @param board the board
     * @throws DatabaseException on SQL problems
     */
    void save(String name, Board board);

    /**
     * Loads a saved board.
     *
     * @param name the name
     * @return the board, or empty if no board has that name
     * @throws DatabaseException on SQL problems
     */
    Optional<Board> load(String name);

    /**
     * Lists the names of all saved boards.
     *
     * @return names in alphabetical order
     */
    List<String> listNames();

    /**
     * Deletes a saved board.
     *
     * @param name the name
     * @return true if something was deleted
     */
    boolean delete(String name);

    /** Closes the database connection. */
    @Override
    void close();
}
