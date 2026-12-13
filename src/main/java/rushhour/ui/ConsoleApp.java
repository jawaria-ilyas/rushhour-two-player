package rushhour.ui;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Scanner;
import java.util.logging.Logger;
import rushhour.db.BoardRepository;
import rushhour.db.DatabaseException;
import rushhour.game.Game;
import rushhour.game.RandomMoveStrategy;
import rushhour.io.BoardFactory;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Role;
import rushhour.model.Vehicle;

/**
 * The command-line interface: an editor mode (build and save boards) and a game mode.
 * It only reads text and prints text; all rules live in the model/game classes.
 */
public class ConsoleApp {

    private static final Logger LOG = Logger.getLogger(ConsoleApp.class.getName());

    private final Scanner in;
    private final PrintStream out;
    private final BoardRepository repository;
    private Board board = BoardFactory.defaultBoard();

    /**
     * Creates the app.
     *
     * @param in         where commands are read from
     * @param out        where text is printed
     * @param repository where boards are saved/loaded
     */
    public ConsoleApp(Scanner in, PrintStream out, BoardRepository repository) {
        this.in = in;
        this.out = out;
        this.repository = repository;
    }

    /** @return the board currently being edited */
    public Board getBoard() {
        return board;
    }

    /**
     * Replaces the board being edited.
     *
     * @param board the new board
     */
    public void setBoard(Board board) {
        this.board = board;
    }

    /** Runs the editor loop until the user types quit (or the input ends). */
    public void run() {
        out.println("=== Rush Hour for two players ===");
        out.println("You are in the EDITOR. Type 'help' for commands, 'play' to start a game.");
        boolean running = true;
        while (running) {
            out.print("> ");
            out.flush();
            if (!in.hasNextLine()) {
                break;
            }
            running = handleEditorCommand(in.nextLine());
        }
        out.println("Bye!");
    }

    /**
     * Executes one editor command.
     *
     * @param line the typed line
     * @return false if the program should stop
     */
    boolean handleEditorCommand(String line) {
        String[] p = line.trim().split("\\s+");
        if (p[0].isEmpty()) {
            return true;
        }
        try {
            switch (p[0].toLowerCase()) {
                case "help":
                    printEditorHelp();
                    break;
                case "show":
                    out.println(board);
                    break;
                case "new":
                    need(p, 3, "new <rows> <cols>");
                    board = new Board(Integer.parseInt(p[1]), Integer.parseInt(p[2]));
                    out.println("Empty board created.");
                    break;
                case "default":
                    board = BoardFactory.defaultBoard();
                    out.println("Default board loaded.");
                    break;
                case "add":
                    if (p.length < 6 || p.length > 7) {
                        throw new IllegalArgumentException(
                                "Usage: add <id> <position> <length> <H|V> <A|B|N> [exit]");
                    }
                    board.addVehicle(BoardFactory.parseVehicle(p[1], p[2], p[3], p[4], p[5],
                            p.length == 7 ? p[6] : null));
                    out.println(board);
                    break;
                case "remove":
                    need(p, 2, "remove <id>");
                    if (board.removeVehicle(p[1].charAt(0))) {
                        out.println(board);
                    } else {
                        out.println("No such vehicle.");
                    }
                    break;
                case "loadfile":
                    need(p, 2, "loadfile <path>");
                    board = BoardFactory.fromFile(Path.of(p[1]));
                    out.println(board);
                    break;
                case "savefile":
                    need(p, 2, "savefile <path>");
                    BoardFactory.saveToFile(board, Path.of(p[1]));
                    out.println("Written to " + p[1]);
                    break;
                case "save":
                    need(p, 2, "save <name>");
                    repository.save(p[1], board);
                    out.println("Saved to database as '" + p[1] + "'.");
                    break;
                case "load":
                    need(p, 2, "load <name>");
                    board = repository.load(p[1]).orElseThrow(
                            () -> new IllegalArgumentException("No saved board named '" + p[1] + "'"));
                    out.println(board);
                    break;
                case "list":
                    List<String> names = repository.listNames();
                    out.println(names.isEmpty() ? "(no saved boards)" : String.join(", ", names));
                    break;
                case "delete":
                    need(p, 2, "delete <name>");
                    out.println(repository.delete(p[1]) ? "Deleted." : "No such board.");
                    break;
                case "play":
                    playGame();
                    break;
                case "quit":
                case "exit":
                    return false;
                default:
                    out.println("Unknown command. Type 'help'.");
            }
        } catch (IllegalArgumentException | IOException | DatabaseException e) {
            out.println("Error: " + e.getMessage());
        }
        return true;
    }

    /**
     * Displays the available commands for editing and managing a board.
     */

    private void printEditorHelp() {
        out.println("Editor commands:");
        out.println("  show                         print the board");
        out.println("  new <rows> <cols>            empty board (max 26x26)");
        out.println("  default                      the built-in board");
        out.println("  add <id> <pos> <len> <H|V> <A|B|N> [exit]");
        out.println("                               e.g. add C e1 3 V N   or   add A a3 2 H A");
        out.println("  remove <id>                  remove a vehicle");
        out.println("  loadfile <path> / savefile <path>   level text file");
        out.println("  save <name> / load <name> / list / delete <name>   database");
        out.println("  play                         start a game on this board");
        out.println("  quit");
    }

    /** Runs one game: human (car A) against the random machine (car B). */
    private void playGame() {
        Game game = new Game(board, new RandomMoveStrategy(new Random()));
        Vehicle a = game.getBoard().getHero(Role.HERO_A);
        Vehicle b = game.getBoard().getHero(Role.HERO_B);
        out.println("Game started! You move first.");
        out.println("You control car " + a.id() + " (exit: " + a.exit().name().toLowerCase() + ").");
        out.println("The machine controls car " + b.id() + " (exit: " + b.exit().name().toLowerCase() + ").");
        out.println("Type 'help' for game commands.");
        out.println(game.getBoard());
        while (!game.isOver()) {
            if (game.isHumansTurn()) {
                out.print("game> ");
                out.flush();
                if (!in.hasNextLine() || !handleGameCommand(game, in.nextLine())) {
                    out.println("Game abandoned.");
                    LOG.info("Game abandoned by the user after " + game.getMoveCount() + " moves");
                    return;
                }
            } else {
                Board before = game.getBoard();
                Optional<Move> m = game.machineMove();
                m.ifPresent(mv -> out.println("Machine plays: " + MoveParser.format(before, mv)));
                out.println(game.getBoard());
            }
        }
        if (game.getWinner() == Role.HERO_A) {
            out.println("*** You win! ***");
        } else if (game.getWinner() == Role.HERO_B) {
            out.println("*** The machine wins! ***");
        } else {
            out.println("*** Draw: nobody can move. ***");
        }
    }

    /**
     * Executes one command typed during a game.
     *
     * @param game the running game
     * @param line the typed line
     * @return false if the user wants to leave the game
     */
    boolean handleGameCommand(Game game, String line) {
        String[] p = line.trim().split("\\s+");
        if (p[0].isEmpty()) {
            return true;
        }
        try {
            switch (p[0].toLowerCase()) {
                case "move":
                    need(p, 4, "move <id> <left|right|up|down> <steps|out>");
                    Board before = game.getBoard();
                    Move m = MoveParser.parse(before, p[1], p[2], p[3]);
                    game.humanMove(m);
                    out.println("You play: " + MoveParser.format(before, m));
                    out.println(game.getBoard());
                    break;
                case "moves":
                    Board current = game.getBoard();
                    List<String> texts = new ArrayList<>();
                    for (Move mv : current.legalMoves()) {
                        texts.add(MoveParser.format(current, mv));
                    }
                    out.println(texts.size() + " legal moves: " + String.join("; ", texts));
                    break;
                case "show":
                    out.println(game.getBoard());
                    break;
                case "help":
                    out.println("  move <id> <left|right|up|down> <steps>   slide a vehicle");
                    out.println("  move A right out                         slide a hero car out of the grid");
                    out.println("  moves                                    list all legal moves");
                    out.println("  show / quit");
                    break;
                case "quit":
                    return false;
                default:
                    out.println("Unknown command. Type 'help'.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            LOG.info("Rejected input '" + line.trim() + "': " + e.getMessage());
            out.println("Not allowed: " + e.getMessage());
        }
        return true;
    }

    /**
     * Checks that a command has the expected number of parts.
     *
     * @param parts the parts of the entered command
     * @param count the required number of parts
     * @param usage the usage message to display if the count is incorrect
     * @throws IllegalArgumentException if the number of parts is incorrect
     */

    private static void need(String[] parts, int count, String usage) {
        if (parts.length != count) {
            throw new IllegalArgumentException("Usage: " + usage);
        }
    }
}
