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
    public boolean isEqual(HexCell cell){
        return (this.a == cell.a ) && (this.b == cell.b) && (this.c == cell.c);
    }

    @Override
    public String toString() {
        return a + "-" + b + "-" + c;
    }
}

