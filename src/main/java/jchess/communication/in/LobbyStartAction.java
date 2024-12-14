package jchess.communication.in;

import java.math.BigInteger;

/**
 * Deserialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "userId": "number",
 *     "auth": "string",
 *     "lobbyId": "number"
 * }
 *}
 */
public class LobbyStartAction extends AuthAction {
    private BigInteger lobbyId;

    public BigInteger getLobbyId() {
        return lobbyId;
    }
}
