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

    public BigInteger getGameId() {
        return this.gameId;
    }
}

class TestPiece {
    private BigInteger userId;
    private String piece;

    public BigInteger getUserId() {
        return this.userId;
    }

    public String getPiece() {
        return this.piece;
    }
}

class TestCell {
    private int a;
    private int b;
    private int c;
    private TestPiece piece;

    public int getA() {
        return this.a;
    }

    public int getB() {
        return this.b;
    }

    public int getC() {
        return this.c;
    }

    public TestPiece getPiece() {
        return this.piece;
    }
}

class TestGameSnapshot {
    private BigInteger id;
    private BigInteger userIdWhite;
    private BigInteger userIdBlack;
    private BigInteger userIdRed;
    private BigInteger activeUserId;
    private List<TestCell> occupiedCells;

    public BigInteger getId() {
        return this.id;
    }

    public BigInteger getUserIdWhite() {
        return this.userIdWhite;
    }

    public BigInteger getUserIdBlack() {
        return this.userIdBlack;
    }

    public BigInteger getUserIdRed() {
        return this.userIdRed;
    }

    public BigInteger getActiveUserId() {
        return this.activeUserId;
    }

    public List<TestCell> getOccupiedCells() {
        return this.occupiedCells;
    }
}

class TestSocketMessage<T> {
    private T payload;
    private String type;

    public String getType() {
        return this.type;
    }

    public T getPayload() {
        return this.payload;
    }
}

class TestSocketLobbyUpdate extends TestSocketMessage<TestLobby> {
}

class TestSocketLobbyStart extends TestSocketMessage<TestLobbyStart> {
}

class TestSocketGameSnapshot extends TestSocketMessage<TestGameSnapshot> {
}