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
 *     "cell": "CellPosition"
 * }
 *}
 *
 * @see CellPosition
 */
public class MoveSearchAction extends AuthAction {
    private BigInteger gameId;
    private CellPosition cell;

    public BigInteger getGameId() {
        return this.gameId;
    }

    public CellPosition getCell() {
        return this.cell;
    }
}
