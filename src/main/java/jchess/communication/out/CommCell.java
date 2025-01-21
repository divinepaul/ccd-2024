package jchess.communication.out;

import jchess.HexCell;

/**
 * Serialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "a": "number",
 *     "b": "number",
 *     "c": "number",
 *     "piece": "string",
 *     "userId": "number"
 * }
 *}
 */
public class CommCell implements JsonSerializable {
    private final int a;
    private final int b;
    private final int c;
    private final CommPiece piece;

    CommCell(final HexCell cell, final CommPiece piece) {
        this.a = cell.getA();
        this.b = cell.getB();
        this.c = cell.getC();
        this.piece = piece;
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

    public CommPiece getPiece() {
        return this.piece;
    }
}
