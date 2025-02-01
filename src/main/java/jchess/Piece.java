/*
#    This program is free software: you can redistribute it and/or modify
#    it under the terms of the GNU General Public License as published by
#    the Free Software Foundation, either version 3 of the License, or
#    (at your option) any later version.
#
#    This program is distributed in the hope that it will be useful,
#    but WITHOUT ANY WARRANTY; without even the implied warranty of
#    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
#    GNU General Public License for more details.
#
#    You should have received a copy of the GNU General Public License
#    along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

/*
 * Authors:
 * Mateusz Sławomir Lach ( matlak, msl )
 * Damian Marciniak
 */
package jchess;

import java.util.function.Predicate;

/**
 * Class to represent a piece (any kind) - this class should be extended to
 * represent pawn, bishop etc.
 */
public abstract class Piece implements Comparable<Piece> {
    private final Player player;
    private final PieceType type;

    Piece(final Player player, final PieceType type) {
        this.player = player;
        this.type = type;
    }

    /*
     * player dependent coordinate view, allows for player independent move function.
     */
    abstract boolean reachable(final RelativePosition delta, final Predicate<RelativePosition> isOccupied);

    abstract void onMove(final HexCell oldCell, final HexCell newCell);

    public boolean canMove(final HexCell origin, final HexCell target, final Chessboard chessboard) {
        final int da = target.getA() - origin.getA();
        final int db = target.getB() - origin.getB();
        final int dc = target.getC() - origin.getC();

        final Predicate<RelativePosition> isOccupied = rel -> {
            final HexCell cell = switch (this.getPlayer().getColor()) {
                case WHITE ->
                        chessboard.getHexCell(origin.getA() + rel.deltaRight(), origin.getB() + rel.deltaBase(), origin.getC() + rel.deltaLeft());
                case BLACK ->
                        chessboard.getHexCell(origin.getA() + rel.deltaBase(), origin.getB() + rel.deltaLeft(), origin.getC() + rel.deltaRight());
                default ->
                        chessboard.getHexCell(origin.getA() + rel.deltaLeft(), origin.getB() + rel.deltaRight(), origin.getC() + rel.deltaBase());
            };

            if (cell.getPiece().isPresent()) {
                System.out.println("WEEEWOOO " + cell);
            }

            return cell.getPiece().isPresent();
        };

        return switch (this.getPlayer().getColor()) {
            case WHITE -> this.reachable(new RelativePosition(db, da, dc), isOccupied);
            case BLACK -> this.reachable(new RelativePosition(da, dc, db), isOccupied);
            default -> this.reachable(new RelativePosition(dc, db, da), isOccupied);
        };
    }

    public PieceType getType() {
        return this.type;
    }

    public Player getPlayer() {
        return this.player;
    }

    @Override
    public int compareTo(final Piece o) {
        return Integer.compare(this.type.value, o.type.value);
    }
}

record RelativePosition(int deltaBase, int deltaRight, int deltaLeft) {
}