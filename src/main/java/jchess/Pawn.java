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

public class Pawn extends Piece {
    private boolean firstMove = true;

    public Pawn(final Player player) {
        super(player, PieceType.PAWN);
    }

    /*
     * Reaches all pieces that are to the front-left or front-right of it, except for the first turn
     */
    @Override
    public boolean reachable(final RelativePosition relativePosition, final Predicate<RelativePosition> isOccupied) {
        if (isOccupied.test(relativePosition)) {
            return reachableFoe(relativePosition);
        }

        return reachableEmpty(relativePosition, isOccupied);
    }

    @Override
    void onMove(final HexCell oldCell, final HexCell newCell) {
        this.firstMove = false;

        if (Pawn.isOnBaseline(newCell)) {
            this.promote(newCell);
        }
    }

    private boolean reachableFoe(final RelativePosition relativePosition) {
        return relativePosition.deltaBase() == 1 && (relativePosition.deltaRight() == -2 || relativePosition.deltaLeft() == -2);
    }

    private boolean reachableEmpty(final RelativePosition relativePosition, final Predicate<RelativePosition> isOccupied) {
        if (relativePosition.deltaBase() == 1 && (relativePosition.deltaRight() == -1 || relativePosition.deltaLeft() == -1)) {
            return true;
        }
        if (this.firstMove) {
            if (relativePosition.deltaBase() == 2 && relativePosition.deltaRight() == -2) {
                return !isOccupied.test(new RelativePosition(1, -1, relativePosition.deltaLeft()));
            }
            if (relativePosition.deltaBase() == 2 && relativePosition.deltaLeft() == -2) {
                return !isOccupied.test(new RelativePosition(1, relativePosition.deltaRight(), -1));
            }
        }
        return false;
    }

    private void promote(final HexCell cell) {
        final Queen queen = new Queen(this.getPlayer());
        cell.setPiece(queen);
    }

    private static boolean isOnBaseline(final HexCell cell) {
        return cell.getA() == 0
                || cell.getB() == 0
                || cell.getC() == 0;
    }
}
