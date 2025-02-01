package jchess;

import java.util.Optional;

/** Immutable class to hold the a,b,c cordintes of a chessboard cell */
public class HexCell {
    private final int a;
    private final int b;
    private final int c;

    private Optional<Piece> piece;

    HexCell(final int a, final int b, final int c) {
        this.a = a;
        this.b = b;
        this.c = c;
        this.piece = Optional.empty();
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

    public void setPiece(final Piece piece) {
        this.piece = Optional.of(piece);
    }

    public void removePiece() {
        this.piece = Optional.empty();
    }

    public Optional<Piece> getPiece() {
        return this.piece;
    }

    /*
     * A cell is a direct neighbour of another cell exactly when
     * the cell's indices are one larger on one dimension, one smaller on another dimension and equal on the 3rd dimension.
     * Because the sum of a cell's indices is constrained, this equates to all cells whose sum of all absolute index differences is 2.
     */
    public boolean isNeighbour(final HexCell cell) {
        int diff = Math.abs(this.a - cell.a);
        diff += Math.abs(this.b - cell.b);
        diff += Math.abs(this.c - cell.c);

        return diff == 2;
    }

    boolean isOccupiedByFriendly(final Player player) {
        return this.piece.map(p -> p.getPlayer().equals(player))
                .orElse(false);
    }

    @Override
    public boolean equals(Object object) {
        if (object instanceof HexCell) {
            HexCell cell = (HexCell) object;
            return (this.a == cell.a) && (this.b == cell.b) && (this.c == cell.c);
        }
        return false;
    }

    @Override
    public int hashCode() {
        int hash = 17; // Start with a non-zero constant
        hash = 31 * hash + a; // Multiply by a prime and add the field
        hash = 31 * hash + b; // Repeat for each field
        hash = 31 * hash + c;
        return hash;
    }

    @Override
    public String toString() {
        return a + "-" + b + "-" + c;
    }
}
