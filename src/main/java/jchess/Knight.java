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
 * Class to represent a chess pawn knight
 */
public class Knight extends Piece {

    Knight(final Player player) {
        super(player, PieceType.KNIGHT);
    }

    @Override
    public boolean reachable(final RelativePosition relativePosition, final Predicate<RelativePosition> isOccupied) {
        final int absBase = Math.abs(relativePosition.deltaBase());
        final int absRight = Math.abs(relativePosition.deltaRight());
        final int absLeft = Math.abs(relativePosition.deltaLeft());

        if (absBase + absLeft + absRight != 6) {
            return false;
        }

        if (absBase == 3 && absRight == 2) {
            return true;
        }
        if (absBase == 3 && absRight == 1) {
            return true;
        }
        if (absBase == 2 && absRight == 3) {
            return true;
        }
        if (absBase == 2 && absRight == 1) {
            return true;
        }
        if (absBase == 1 && absRight == 3) {
            return true;
        }
        return absBase == 1 && absRight == 2;
    }

    @Override
    void onMove(final HexCell oldCell, final HexCell newCell) {
        // nothing to do
    }
}
