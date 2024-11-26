package jchess;

/** Immutable class to hold the a,b,c cordintes of a chessboard cell */
public class HexCell {
    public final int a;
    public final int b;
    public final int c;

    HexCell(int a, int b, int c) {
        this.a = a;
        this.b = b;
        this.c = c;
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
