package jchess.communication.out;

import java.math.BigInteger;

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
    private final CommPieceType piece;
    private final BigInteger userId;

    // TODO 2nd milestone: a lot of parameters, maybe wrap the coordinates in a class/record
    CommCell(final int a, final int b, final int c, final CommPieceType piece, final BigInteger userId) {
        this.a = a;
        this.b = b;
        this.c = c;
        this.piece = piece;
        this.userId = userId;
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

    public CommPieceType getPiece() {
        return this.piece;
    }

    public BigInteger getUserId() {
        return this.userId;
    }
}
