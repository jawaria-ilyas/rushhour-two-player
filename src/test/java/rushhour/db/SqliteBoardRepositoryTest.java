package rushhour.db;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.io.BoardFactory;
import rushhour.model.*;

class SqliteBoardRepositoryTest {

    private SqliteBoardRepository repo;

    @BeforeEach
    void open() {
        repo = new SqliteBoardRepository("jdbc:sqlite::memory:");
    }

    @AfterEach
    void close() {
        repo.close();
    }

    @Test
    void saveThenLoadGivesTheSameBoard() {
        Board original = BoardFactory.defaultBoard();
        repo.save("default", original);
        assertEquals(original, repo.load("default").orElseThrow());
    }

    @Test
    void loadingAnUnknownNameGivesEmpty() {
        assertTrue(repo.load("nothing").isEmpty());
    }

    @Test
    void savingTwiceUnderTheSameNameReplaces() {
        Board small = new Board(2, 3);
        small.addVehicle(new Vehicle('X', 0, 0, 2, Orientation.HORIZONTAL, Role.NEUTRAL, null));
        repo.save("level", BoardFactory.defaultBoard());
        repo.save("level", small);
        assertEquals(small, repo.load("level").orElseThrow());
        assertEquals(List.of("level"), repo.listNames());
    }

    @Test
    void namesAreListedAlphabetically() {
        repo.save("b", BoardFactory.defaultBoard());
        repo.save("a", BoardFactory.defaultBoard());
        assertEquals(List.of("a", "b"), repo.listNames());
    }

    @Test
    void deleteRemovesTheBoard() {
        repo.save("x", BoardFactory.defaultBoard());
        assertTrue(repo.delete("x"));
        assertFalse(repo.delete("x"));
        assertTrue(repo.load("x").isEmpty());
        assertTrue(repo.listNames().isEmpty());
    }

    @Test
    void blankNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> repo.save(" ", BoardFactory.defaultBoard()));
        assertThrows(IllegalArgumentException.class, () -> repo.save(null, BoardFactory.defaultBoard()));
    }

    @Test
    void verticalHeroesWithExitsSurviveTheRoundTrip() {
        Board b = new Board(4, 4);
        b.addVehicle(new Vehicle('A', 0, 0, 2, Orientation.VERTICAL, Role.HERO_A, Direction.DOWN));
        b.addVehicle(new Vehicle('B', 2, 3, 2, Orientation.VERTICAL, Role.HERO_B, Direction.UP));
        repo.save("v", b);
        Board loaded = repo.load("v").orElseThrow();
        assertEquals(Direction.DOWN, loaded.getHero(Role.HERO_A).exit());
        assertEquals(Direction.UP, loaded.getHero(Role.HERO_B).exit());
        assertEquals(b, loaded);
    }

    @Test
    void dataSurvivesClosingTheDatabase(@TempDir Path dir) {
        String url = "jdbc:sqlite:" + dir.resolve("test.db");
        try (SqliteBoardRepository first = new SqliteBoardRepository(url)) {
            first.save("kept", BoardFactory.defaultBoard());
        }
        try (SqliteBoardRepository second = new SqliteBoardRepository(url)) {
            assertEquals(BoardFactory.defaultBoard(), second.load("kept").orElseThrow());
        }
    }
}
