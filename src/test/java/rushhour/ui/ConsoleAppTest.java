package rushhour.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import rushhour.db.SqliteBoardRepository;

class ConsoleAppTest {

    private String run(String input) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (SqliteBoardRepository repo = new SqliteBoardRepository("jdbc:sqlite::memory:")) {
            new ConsoleApp(new Scanner(input), new PrintStream(bytes), repo).run();
        }
        return bytes.toString();
    }

    @Test
    void editorCanBuildSaveListAndLoad() {
        String out = run("new 3 4\nadd A a1 2 H A\nadd B c3 2 H B\nsave mine\nlist\nload mine\nquit\n");
        assertTrue(out.contains("mine"));
        assertFalse(out.contains("Error"));
    }

    @Test
    void editorReportsErrorsInsteadOfCrashing() {
        String out = run("new 3 4\nadd A a1 2 H A\nadd C a1 2 V N\nload nothing\nfoo\nquit\n");
        assertTrue(out.contains("overlaps"));
        assertTrue(out.contains("No saved board"));
        assertTrue(out.contains("Unknown command"));
    }

    @Test
    void humanCanWinASimpleGame() {
        String out = run("new 2 5\nadd A a1 2 H A\nadd B d2 2 H B\nplay\nmove A right out\nquit\n");
        assertTrue(out.contains("You win"));
    }

    @Test
    void illegalGameMoveIsRefused() {
        String out = run("new 2 5\nadd A a1 2 H A\nadd B d2 2 H B\nplay\nmove A up 1\nquit\nquit\n");
        assertTrue(out.contains("Not allowed"));
        assertTrue(out.contains("Game abandoned"));
    }

    @Test
    void playWithoutHeroesIsRefused() {
        String out = run("new 3 3\nplay\nquit\n");
        assertTrue(out.contains("Error"));
    }
}
