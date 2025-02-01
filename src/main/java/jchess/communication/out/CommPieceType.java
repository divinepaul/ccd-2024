package jchess.communication.out;

import jchess.PieceType;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public enum CommPieceType {
    PAWN,
    ROOK,
    KNIGHT,
    BISHOP,
    QUEEN,
    KING,
    INFILTRATOR;

    private static final Map<PieceType, CommPieceType> PIECE_MAPPING = new HashMap<>();

    static {
        PIECE_MAPPING.put(PieceType.PAWN, PAWN);
        PIECE_MAPPING.put(PieceType.ROOK, ROOK);
        PIECE_MAPPING.put(PieceType.KNIGHT, KNIGHT);
        PIECE_MAPPING.put(PieceType.BISHOP, BISHOP);
        PIECE_MAPPING.put(PieceType.QUEEN, QUEEN);
        PIECE_MAPPING.put(PieceType.KING, KING);
        PIECE_MAPPING.put(PieceType.INFILTRATOR, INFILTRATOR);
    }

    public static Optional<CommPieceType> fromPieceType(final PieceType pieceType) {
        return Optional.ofNullable(PIECE_MAPPING.get(pieceType));
    }
}
