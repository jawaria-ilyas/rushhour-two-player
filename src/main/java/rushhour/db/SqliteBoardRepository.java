package rushhour.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;
import rushhour.model.Board;
import rushhour.model.Direction;
import rushhour.model.Orientation;
import rushhour.model.Role;
import rushhour.model.Vehicle;

/**
 * Stores boards in a local SQLite database (a single file).
 * Two tables: boards (name + size) and vehicles (one row per vehicle, linked by board_id).
 */
public class SqliteBoardRepository implements BoardRepository {

    private static final Logger LOG = Logger.getLogger(SqliteBoardRepository.class.getName());

    private final Connection connection;

    /**
     * Opens (and if needed creates) the database.
     *
     * @param jdbcUrl e.g. "jdbc:sqlite:rushhour.db" or "jdbc:sqlite::memory:" for tests
     * @throws DatabaseException if the connection fails
     */
    public SqliteBoardRepository(String jdbcUrl) {
        try {
            connection = DriverManager.getConnection(jdbcUrl);
            createTables();
        } catch (SQLException e) {
            throw new DatabaseException("Cannot open database " + jdbcUrl, e);
        }
    }

    /**
     * Creates the boards and vehicles tables in the database
     * if they do not already exist.
     *
     * @throws SQLException if a database error occurs
     */

    private void createTables() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS boards ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "name TEXT NOT NULL UNIQUE, "
                    + "num_rows INTEGER NOT NULL, "
                    + "num_cols INTEGER NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS vehicles ("
                    + "board_id INTEGER NOT NULL, "
                    + "vehicle_id TEXT NOT NULL, "
                    + "row_idx INTEGER NOT NULL, "
                    + "col_idx INTEGER NOT NULL, "
                    + "vlength INTEGER NOT NULL, "
                    + "orientation TEXT NOT NULL, "
                    + "role TEXT NOT NULL, "
                    + "exit_dir TEXT, "
                    + "PRIMARY KEY (board_id, vehicle_id))");
        }
    }

    /**
     * Saves the board inside one transaction (all rows are saved or none).
     *
     * @param name  the name
     * @param board the board
     * @throws IllegalArgumentException if the name is blank
     * @throws DatabaseException        on SQL problems
     */
    @Override
    public void save(String name, Board board) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Board name must not be empty");
        }
        try {
            connection.setAutoCommit(false);
            try {
                deleteByName(name);
                long id = insertBoard(name, board);
                insertVehicles(id, board);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not save board '" + name + "'", e);
        }
        LOG.info("Board saved to database as '" + name + "'");
    }

    /**
     * Inserts a board's name and dimensions into the database.
     *
     * @param name the name of the board
     * @param board the board to insert
     * @return the generated database ID of the board
     * @throws SQLException if a database error occurs
     */

    private long insertBoard(String name, Board board) throws SQLException {
        String sql = "INSERT INTO boards(name, num_rows, num_cols) VALUES (?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setInt(2, board.getRows());
            ps.setInt(3, board.getCols());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong(1);
            }
        }
    }

    /**
     * Inserts all non-exited vehicles belonging to a board
     * into the database.
     *
     * @param boardId the database ID of the board
     * @param board the board containing the vehicles
     * @throws SQLException if inserting the vehicles fails
     */

    private void insertVehicles(long boardId, Board board) throws SQLException {
        String sql = "INSERT INTO vehicles(board_id, vehicle_id, row_idx, col_idx, vlength, "
                + "orientation, role, exit_dir) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Vehicle v : board.getVehicles()) {
                if (v.exited()) {
                    continue;
                }
                ps.setLong(1, boardId);
                ps.setString(2, String.valueOf(v.id()));
                ps.setInt(3, v.row());
                ps.setInt(4, v.col());
                ps.setInt(5, v.length());
                ps.setString(6, v.orientation().name());
                ps.setString(7, v.role().name());
                if (v.exit() == null) {
                    ps.setNull(8, Types.VARCHAR);
                } else {
                    ps.setString(8, v.exit().name());
                }
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /**
     * Deletes a board and its associated vehicles using the board name.
     *
     * @param name the name of the board to delete
     * @return true if the board existed and was deleted, otherwise false
     * @throws SQLException if a database error occurs
     */

    private boolean deleteByName(String name) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "DELETE FROM vehicles WHERE board_id IN (SELECT id FROM boards WHERE name = ?)")) {
            ps.setString(1, name);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM boards WHERE name = ?")) {
            ps.setString(1, name);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Loads a board by name.
     *
     * @param name the name
     * @return the board or empty
     * @throws DatabaseException on SQL problems
     */
    @Override
    public Optional<Board> load(String name) {
        try {
            long id;
            Board board;
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT id, num_rows, num_cols FROM boards WHERE name = ?")) {
                ps.setString(1, name);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return Optional.empty();
                    }
                    id = rs.getLong(1);
                    board = new Board(rs.getInt(2), rs.getInt(3));
                }
            }
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT vehicle_id, row_idx, col_idx, vlength, orientation, role, exit_dir "
                            + "FROM vehicles WHERE board_id = ? ORDER BY vehicle_id")) {
                ps.setLong(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String exitText = rs.getString(7);
                        board.addVehicle(new Vehicle(
                                rs.getString(1).charAt(0), rs.getInt(2), rs.getInt(3), rs.getInt(4),
                                Orientation.valueOf(rs.getString(5)), Role.valueOf(rs.getString(6)),
                                exitText == null ? null : Direction.valueOf(exitText)));
                    }
                }
            }
            LOG.info("Board '" + name + "' loaded from database");
            return Optional.of(board);
        } catch (SQLException e) {
            throw new DatabaseException("Could not load board '" + name + "'", e);
        }
    }

    /** @return saved board names in alphabetical order */
    @Override
    public List<String> listNames() {
        List<String> names = new ArrayList<>();
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT name FROM boards ORDER BY name")) {
            while (rs.next()) {
                names.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Could not list boards", e);
        }
        return names;
    }

    /**
     * Deletes a board and its vehicles.
     *
     * @param name the name
     * @return true if it existed
     */
    @Override
    public boolean delete(String name) {
        try {
            boolean deleted = deleteByName(name);
            if (deleted) {
                LOG.info("Board '" + name + "' deleted from database");
            }
            return deleted;
        } catch (SQLException e) {
            throw new DatabaseException("Could not delete board '" + name + "'", e);
        }
    }

    /** Closes the connection (errors are only logged). */
    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            LOG.warning("Could not close database: " + e.getMessage());
        }
    }
}
