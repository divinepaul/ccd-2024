package jchess.communication.out;

import jchess.core.CoreGame;

import java.math.BigInteger;

/**
 * Serialization type for the game start signal JSON. The signal transfers the game ID under which all clients must connect
 * on the game socket. The signal is broadcast to all lobby members on game start via the corresponding lobby socket.
 * {@snippet lang = JSON:
 * {
 *     "gameId": "number"
 * }
 *}
 */
public class CommGameStart implements JsonSerializable {
    private final BigInteger gameId;

    public CommGameStart(final CoreGame game) {
        this.gameId = game.getId();
    }

    public BigInteger getGameId() {
        return this.gameId;
    }
}
