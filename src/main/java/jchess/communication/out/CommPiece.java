package jchess.communication.out;

import jchess.core.CoreUser;

import java.math.BigInteger;

public class CommPiece {
    private final CommPieceType piece;
    private final BigInteger userId;

    public CommPiece(final CoreUser user, final CommPieceType pieceType) {
        this.piece = pieceType;
        this.userId = user.getId();
    }

    public CommPieceType getPiece() {
        return this.piece;
    }

    public BigInteger getUserId() {
        return this.userId;
    }
}
