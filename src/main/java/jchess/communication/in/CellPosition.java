package jchess.communication.in;

/**
 * Deserialization type for chessboard cell positions.
 * {@snippet lang = JSON:
 * {
 *     "a": "number",
 *     "b": "number",
 *     "c": "number"
 * }
 *}
 */
public class CellPosition {
    private int a;
    private int b;
}
