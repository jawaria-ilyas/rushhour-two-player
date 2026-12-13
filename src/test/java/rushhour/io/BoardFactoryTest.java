package rushhour.io;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.model.*;

class BoardFactoryTest {

    @Test
    void defaultBoardIsValidAndPlayable() {
        Board b = BoardFactory.defaultBoard();
        assertEquals(6, b.getRows());
        assertEquals(12, b.getCols());
        assertEquals(8, b.getVehicles().size());
        assertTrue(b.hasBothHeroes());
        assertEquals(Direction.RIGHT, b.getHero(Role.HERO_A).exit());
        assertEquals(Direction.LEFT, b.getHero(Role.HERO_B).exit());
        assertNull(b.getWinner());
        assertFalse(b.legalMoves().isEmpty());
    }

    @Test
    void parsesAValidFileWithCommentsAndBlankLines() {
        Board b = BoardFactory.fromLines(List.of(
                "# comment", "", "SIZE 3 5",
                "CAR A a1 2 H HERO_A RIGHT",
                "car B d3 2 h b",
                "CAR C c2 2 V N"));
        assertEquals(3, b.getRows());
        assertEquals(5, b.getCols());
        assertEquals(Direction.LEFT, b.getVehicle('B').exit());     // default for hero B
        assertEquals(Orientation.VERTICAL, b.getVehicle('C').orientation());
    }

    @Test
    void roundTripThroughText() {
        Board original = BoardFactory.defaultBoard();
        String text = BoardFactory.toText(original);
        assertTrue(text.startsWith("SIZE 6 12\n"));
        Board again = BoardFactory.fromLines(Arrays.asList(text.split("\n")));
        assertEquals(original, again);
    }

    @Test
    void badFilesAreRejectedWithLineNumbers() {
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.fromLines(List.of()));
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.fromLines(List.of("CAR A a1 2 H A")));
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.fromLines(List.of("SIZE 3")));
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.fromLines(List.of("SIZE 3 3", "SIZE 3 3")));
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.fromLines(List.of("SIZE x y")));
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.fromLines(List.of("SIZE 3 3", "HELLO")));
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.fromLines(List.of("SIZE 3 3", "CAR A a1")));
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () ->
                BoardFactory.fromLines(List.of("SIZE 3 3", "CAR A a1 2 H A", "CAR C a1 2 V N")));
        assertTrue(e.getMessage().startsWith("Line 3"));
    }

    @Test
    void parseVehicleChecksEveryPiece() {
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.parseVehicle("AB", "a1", "2", "H", "N", null));
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.parseVehicle("A", "zz", "2", "H", "N", null));
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.parseVehicle("A", "a1", "two", "H", "N", null));
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.parseVehicle("A", "a1", "2", "Q", "N", null));
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.parseVehicle("A", "a1", "2", "H", "Q", null));
        assertThrows(IllegalArgumentException.class, () -> BoardFactory.parseVehicle("A", "a1", "2", "H", "N", "left"));
        assertEquals(Direction.UP, BoardFactory.parseVehicle("B", "a1", "2", "V", "B", null).exit());
    }

    @Test
    void readsAndWritesFiles(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("level.txt");
        BoardFactory.saveToFile(BoardFactory.defaultBoard(), file);
        assertEquals(BoardFactory.defaultBoard(), BoardFactory.fromFile(file));
        assertThrows(IOException.class, () -> BoardFactory.fromFile(dir.resolve("missing.txt")));
    }

    @Test
    void loadOrDefaultFallsBack(@TempDir Path dir) throws IOException {
        Board def = BoardFactory.defaultBoard();
        assertEquals(def, BoardFactory.loadOrDefault(null));
        assertEquals(def, BoardFactory.loadOrDefault("  "));
        assertEquals(def, BoardFactory.loadOrDefault(dir.resolve("nope.txt").toString()));

        Path broken = dir.resolve("broken.txt");
        Files.writeString(broken, "this is not a level");
        assertEquals(def, BoardFactory.loadOrDefault(broken.toString()));

        Path oneHero = dir.resolve("onehero.txt");
        Files.writeString(oneHero, "SIZE 2 4\nCAR A a1 2 H A\n");
        assertEquals(def, BoardFactory.loadOrDefault(oneHero.toString()));

        Path good = dir.resolve("good.txt");
        Files.writeString(good, "SIZE 2 4\nCAR A a1 2 H A\nCAR B c2 2 H B\n");
        Board loaded = BoardFactory.loadOrDefault(good.toString());
        assertEquals(2, loaded.getRows());
        assertEquals(4, loaded.getCols());
    }
}
