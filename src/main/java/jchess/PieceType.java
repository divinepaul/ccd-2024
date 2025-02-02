package jchess;

import java.util.Optional;

public enum PieceType {
    PAWN(1),
    INFILTRATOR(1),
    ROOK(5),
    KNIGHT(3),
    BISHOP(3),
    QUEEN(9),
    KING(0);

    public final int value;

    PieceType(final int value) {
        this.value = value;
    }

    public static Optional<PieceType> fromString(final String pieceType) {
        for (final PieceType piece : PieceType.values()) {
            if (piece.toString().equals(pieceType)) {
                return Optional.of(piece);
            }
        }

        return Optional.empty();
    }
}
