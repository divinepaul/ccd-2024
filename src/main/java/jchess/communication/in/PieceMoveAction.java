package jchess.communication.in;

import jchess.communication.bidirectional.CellPosition;

import java.math.BigInteger;

/**
 * Deserialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "userId": "number",
 *     "auth": "string",
 *     "gameId": "number",
 *     "origin": "CellPosition",
 *     "target": "CellPosition"
 * }
 *}
 *
 * @see CellPosition
 */
public class PieceMoveAction extends AuthAction {
    private BigInteger gameId;
    private CellPosition origin;
    private CellPosition target;

    public BigInteger getGameId() {
        return this.gameId;
    }

    public CellPosition getOrigin() {
        return this.origin;
    }

    public CellPosition getTarget() {
        return this.target;
    }
}
