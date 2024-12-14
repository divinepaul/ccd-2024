package jchess.communication.out;

import jchess.core.CoreLobby;
import jchess.core.CoreUser;

import java.math.BigInteger;
import java.util.List;

/**
 * Serialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "id": "number",
 *     "lobbyName": "string",
 *     "userIds": "number[]",
 *     "ownerId": "number"
 * }
 *}
 */
public class CommLobby extends CommObject {
    private final String lobbyName;
    private final List<BigInteger> userIds;
    private final BigInteger ownerId;

    public CommLobby(final CoreLobby lobby) {
        super(lobby);
        this.lobbyName = lobby.getName();
        this.ownerId = lobby.getOwner().getId();
        this.userIds = lobby.getUsers()
                .stream()
                .map(CoreUser::getId)
                .toList();
    }

    public String getLobbyName() {
        return this.lobbyName;
    }

    public BigInteger getOwnerId() {
        return this.ownerId;
    }

    public List<BigInteger> getUserIds() {
        return this.userIds;
    }
}
