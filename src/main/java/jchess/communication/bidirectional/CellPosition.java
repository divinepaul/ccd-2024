package jchess.communication.bidirectional;

import jchess.HexCell;
import jchess.communication.out.JsonSerializable;

/**
 * Serialization and Deserialization type for chessboard cell positions.
 * {@snippet lang = JSON:
 * {
 *     "a": "number",
 *     "b": "number",
 *     "c": "number"
 * }
 *}
 */
public class CellPosition implements JsonSerializable {
    private int a = -1;
    private int b = -1;
    private int c = -1;

    public CellPosition(final int a, final int b, final int c) {
        this.a = a;
        this.b = b;
        this.c = c;
    }

    /**
     * Reserved for GSON serialization.
     */
    CellPosition() {
        // reserved for GSON serialization.
    }

    public CellPosition(final HexCell cell) {
        this.a = cell.getA();
        this.b = cell.getB();
        this.c = cell.getC();
    }

    public int getA() {
        return this.a;
    }

    public int getB() {
        return this.b;
    }

    public int getC() {
        return this.c;
    }
}
