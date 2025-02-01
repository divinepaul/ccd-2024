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

public class Rook extends Piece {

    Rook(final Player player) {
        super(player, PieceType.ROOK);// call initializer of super type: Piece
    }

    @Override
    public boolean reachable(final RelativePosition relativePosition, final Predicate<RelativePosition> isOccupied) {
        return Rook.canReach(relativePosition, isOccupied);
    }

    @Override
    void onMove(final HexCell oldCell, final HexCell newCell) {
        // nothing to do
    }

    public static boolean canReach(final RelativePosition relativePosition, final Predicate<RelativePosition> isOccupied) {
        if (relativePosition.deltaBase() != 0 && relativePosition.deltaRight() != 0 && relativePosition.deltaLeft() != 0) {
            return false;
        }

        return Rook.noObstaclesInPath(relativePosition, isOccupied);
    }

    private static boolean noObstaclesInPath(final RelativePosition relativePosition, final Predicate<RelativePosition> isOccupied) {
        for (int i = 1; i < Math.max(Math.max(relativePosition.deltaBase(), relativePosition.deltaRight()), relativePosition.deltaLeft()); i++) {
            final int dbase = offset(relativePosition.deltaBase(), i);
            final int right = offset(relativePosition.deltaRight(), i);
            final int left = offset(relativePosition.deltaLeft(), i);

            if (isOccupied.test(new RelativePosition(dbase, right, left))) {
                return false;
            }
        }
        return true;
    }

    private static int offset(final int original, final int i) {
        if (original == 0) {
            return original;
        }

        if (original > 0) {
            return original - i;
        }

        return original + i;
    }
}
