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
 *     "users": "number[]",
 *     "owner": "number"
 * }
 *}
 */
public class CommLobby extends CommObject {
    private final String lobbyName;
    private final List<BigInteger> users;
    private final BigInteger owner;

    public CommLobby(final CoreLobby lobby) {
        super(lobby);
        this.lobbyName = lobby.getName();
        this.owner = lobby.getOwner().getId();
        this.users = lobby.getUsers()
                .stream()
                .map(CoreUser::getId)
                .toList();
    }

    public String getLobbyName() {
        return this.lobbyName;
    }

    public BigInteger getOwner() {
        return this.owner;
    }

    public List<BigInteger> getUsers() {
        return this.users;
    }
}
