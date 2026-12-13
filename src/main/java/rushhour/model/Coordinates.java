package rushhour.model;

/** Converts between text like "c3" and a {@link Cell}. Letter = column, number = row (from 1). */
public final class Coordinates {

    private Coordinates() {
    }

    /**
     * Reads a coordinate such as "a1" or "L6".
     *
     * @param text the coordinate text
     * @return the cell (0-based)
     * @throws IllegalArgumentException if the text is not a letter followed by a number of at least 1
     */
    public static Cell parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Coordinate is missing");
        }
        String t = text.trim().toLowerCase();
        if (t.length() < 2 || t.charAt(0) < 'a' || t.charAt(0) > 'z') {
            throw new IllegalArgumentException("Bad coordinate: " + text);
        }
        int col = t.charAt(0) - 'a';
        int row;
        try {
            row = Integer.parseInt(t.substring(1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Bad coordinate: " + text);
        }
        if (row < 1) {
            throw new IllegalArgumentException("Row must be 1 or more: " + text);
        }
        return new Cell(row - 1, col);
    }

    /**
     * Writes a cell as text, e.g. Cell(2,2) becomes "c3".
     *
     * @param cell the cell
     * @return the coordinate text
     */
    public static String format(Cell cell) {
        return "" + (char) ('a' + cell.col()) + (cell.row() + 1);
    }
}
