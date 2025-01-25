package jchess.server;

import java.math.BigInteger;
import java.util.List;

class TestUser {
    private BigInteger id;
    private String userName;

    public BigInteger getId() {
        return this.id;
    }

    public String getUserName() {
        return this.userName;
    }
}

class TestAuthUser extends TestUser {
    private String auth;

    public String getAuth() {
        return this.auth;
    }
}

class TestLobby {
    private BigInteger id;
    private String lobbyName;
    private List<BigInteger> userIds;
    private BigInteger ownerId;

    public BigInteger getId() {
        return this.id;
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

class TestLobbyStart {
    private BigInteger gameId;
}

class TestSocketMessage<T> {
    private T payload;
    private String messageType;

    public String getMessageType() {
        return this.messageType;
    }

    public T getPayload() {
        return this.payload;
    }
}

class TestSocketLobbyUpdate extends TestSocketMessage<TestLobby> {
}

class TestSocketLobbyStart extends TestSocketMessage<TestLobbyStart> {
}