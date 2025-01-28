package jchess.server;

import jchess.communication.out.CommCell;
import jchess.communication.out.CommPiece;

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

    @Override
    public boolean equals(final Object obj) {
        if (!(obj instanceof final TestPiece other)) {
            return false;
        }
        return this.userId.equals(other.getUserId()) && this.piece.equals(other.getPiece());
    }
}

class TestCellPosition {
    private int a;
    private int b;
    private int c;

    TestCellPosition(final int a, final int b, final int c) {
        this.a = a;
        this.b = b;
        this.c = c;
    }

    TestCellPosition() {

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

    boolean samePosition(final TestCellPosition other) {
        return this.a == other.a && this.b == other.b && this.c == other.c;
    }
}

class TestCell extends TestCellPosition {
    private TestPiece piece;

    public TestPiece getPiece() {
        return this.piece;
    }
}

class TestPossibleMoves {
    private TestCellPosition origin;
    private List<TestCellPosition> targets;

    public TestCellPosition getOrigin() {
        return this.origin;
    }

    public List<TestCellPosition> getTargets() {
        return this.targets;
    }
}

class TestGameSnapshot {
    private BigInteger id;
    private BigInteger userIdWhite;
    private BigInteger userIdBlack;
    private BigInteger userIdRed;
    private BigInteger activeUserId;
    private List<TestCell> occupiedCells;
    private List<CommPiece> userWhiteBank;
    private List<CommPiece> userBlackBank;
    private List<CommPiece> userRedBank;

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

    public List<CommPiece> getUserWhiteBank() {
        return this.userWhiteBank;
    }

    public List<CommPiece> getUserBlackBank() {
        return this.userBlackBank;
    }

    public List<CommPiece> getUserRedBank() {
        return this.userRedBank;
    }
}

class TestGameEnd {
    private BigInteger id;
    private BigInteger checkingPlayerId;
    private BigInteger checkedPlayerId;
    private List<CommCell> occupiedCells;

    public BigInteger getId() {
        return this.id;
    }

    public BigInteger getCheckingPlayerId() {
        return this.checkingPlayerId;
    }

    public BigInteger getCheckedPlayerId() {
        return this.checkedPlayerId;
    }

    public List<CommCell> getOccupiedCells() {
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

class TestSocketGameEnd extends TestSocketMessage<TestGameEnd> {
}