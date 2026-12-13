package rushhour.db;

/** Thrown when something goes wrong with the database (wraps the SQLException). */
public class DatabaseException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception.
     *
     * @param message what we were trying to do
     * @param cause   the original SQL error
     */
    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
