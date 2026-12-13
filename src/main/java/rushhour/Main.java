package rushhour;

import java.util.Scanner;
import rushhour.db.SqliteBoardRepository;
import rushhour.io.BoardFactory;
import rushhour.ui.ConsoleApp;
import rushhour.util.LogSetup;

/** Program entry point. Optional argument: path of a level text file. */
public final class Main {

    private Main() {
    }

    /**
     * Starts logging, opens the database and runs the console interface.
     *
     * @param args optional: path of a level file (if missing or invalid, the default board is used)
     */
    public static void main(String[] args) {
        LogSetup.init("rushhour.log");
        try (SqliteBoardRepository repo = new SqliteBoardRepository("jdbc:sqlite:rushhour.db")) {
            ConsoleApp app = new ConsoleApp(new Scanner(System.in), System.out, repo);
            app.setBoard(BoardFactory.loadOrDefault(args.length > 0 ? args[0] : null));
            app.run();
        }
    }
}
