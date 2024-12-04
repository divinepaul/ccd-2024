package jchess;

public enum PieceType {
    PAWN("P"),
    ROOK("R"),
    KNIGHT("N"),
    BISHOP("B"),
    QUEEN("Q"),
    KING("K");

    public final String notation;

    PieceType(final String notation) {
        this.notation = notation;
    }
}
