package rushhour.model;

/**
 * One square of the board (0-based row and column).
 * A "record" is a short way to write a small class: Java creates the constructor,
 * getters (row(), col()), equals, hashCode and toString for us.
 *
 * @param row row index, 0 is the top row
 * @param col column index, 0 is the left column
 */
public record Cell(int row, int col) {
}
