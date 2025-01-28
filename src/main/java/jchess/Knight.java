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

import java.util.ArrayList;

/**
 * Class to represent a chess pawn knight
 */
public class Knight extends Piece {

    Knight(final Player player) {
        super(player, PieceType.KNIGHT);
    }

    @Override
    public ArrayList<HexCell> allMoves() {
        ArrayList<HexCell> list = new ArrayList<HexCell>();
        // TODO: implment this
        return list;
    }

    @Override
    public boolean reachable(final int deltaBase, final int deltaRight, final int deltaLeft, final boolean occupiedByFoe) {
        final int absBase = Math.abs(deltaBase);
        final int absRight = Math.abs(deltaRight);
        final int absLeft = Math.abs(deltaLeft);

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
}
