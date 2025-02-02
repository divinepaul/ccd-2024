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
 * Class to represent a chess pawn bishop
 */
public class Bishop extends Piece {

    Bishop(final Player player) {
        super(player, PieceType.BISHOP);
    }

    @Override
    public boolean reachable(final RelativePosition relativePosition, final Predicate<RelativePosition> isOccupied) {
        return canReach(relativePosition, isOccupied);
    }

    @Override
    void onMove(final HexCell oldCell, final HexCell newCell) {
        // nothing to do
    }

    public static boolean canReach(final RelativePosition relativePosition, final Predicate<RelativePosition> isOccupied) {
        if (isDiagonal(relativePosition.deltaBase(), relativePosition.deltaRight(), relativePosition.deltaLeft())) {
            return noObstaclesInPath(relativePosition, isOccupied);
        }
        if (isDiagonal(relativePosition.deltaBase(), relativePosition.deltaLeft(), relativePosition.deltaRight())) {
            return noObstaclesInPath(relativePosition, isOccupied);
        }

        if (isDiagonal(relativePosition.deltaRight(), relativePosition.deltaBase(), relativePosition.deltaLeft())) {
            return noObstaclesInPath(relativePosition, isOccupied);
        }
        if (isDiagonal(relativePosition.deltaRight(), relativePosition.deltaLeft(), relativePosition.deltaBase())) {
            return noObstaclesInPath(relativePosition, isOccupied);
        }

        if (isDiagonal(relativePosition.deltaLeft(), relativePosition.deltaBase(), relativePosition.deltaRight())) {
            return noObstaclesInPath(relativePosition, isOccupied);
        }
        return isDiagonal(relativePosition.deltaLeft(), relativePosition.deltaRight(), relativePosition.deltaBase())
                && noObstaclesInPath(relativePosition, isOccupied);
    }

    private static boolean isDiagonal(final int x, final int y, final int z) {
        if (x == 0 || y == 0 || z == 0) {
            return false;
        }
        if (x % 2 != 0) {
            return false;
        }

        return Math.abs(x / y) == 2 && Math.abs(x / z) == 2;
    }

    private static boolean noObstaclesInPath(final RelativePosition relativePosition, final Predicate<RelativePosition> isOccupied) {
        final int min = Math.min(Math.min(Math.abs(relativePosition.deltaBase()), Math.abs(relativePosition.deltaRight())), Math.abs(relativePosition.deltaLeft()));
        for (int i = 1; i < min; i++) {
            final int dbase = offset(relativePosition.deltaBase(), (Math.abs(relativePosition.deltaBase()) == min) ? i : 2 * i);
            final int right = offset(relativePosition.deltaRight(), (Math.abs(relativePosition.deltaRight()) == min) ? i : 2 * i);
            final int left = offset(relativePosition.deltaLeft(), (Math.abs(relativePosition.deltaLeft()) == min) ? i : 2 * i);

            if (isOccupied.test(new RelativePosition(dbase, right, left))) {
                return false;
            }
        }

        return true;
    }

    private static int offset(final int original, final int i) {
        if (original > 0) {
            return original - i;
        }

        return original + i;
    }
}
