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

public class King extends Piece {

    public King(final Player player) {
        super(player, PieceType.KING);
    }

    @Override
    public ArrayList<HexCell> allMoves() {
        ArrayList<HexCell> list = new ArrayList<HexCell>();
        // TODO: implment this
        return list;
    }

    @Override
    public boolean reachable(final int deltaBase, final int deltaRight, final int deltaLeft, final boolean occupiedByFoe) {
        int diff = Math.abs(deltaBase);
        diff += Math.abs(deltaLeft);
        diff += Math.abs(deltaRight);

        return diff == 2 || reachableOutskirt(deltaBase, deltaRight, deltaLeft);
    }

    private boolean reachableOutskirt(final int deltaBase, final int deltaRight, final int deltaLeft) {
        if (Math.abs(deltaBase) == 2 && Math.abs(deltaRight) == 1 && Math.abs(deltaLeft) == 1) {
            return true;
        }
        if (Math.abs(deltaBase) == 1 && Math.abs(deltaRight) == 2 && Math.abs(deltaLeft) == 1) {
            return true;
        }
        return Math.abs(deltaBase) == 1 && Math.abs(deltaRight) == 1 && Math.abs(deltaLeft) == 2;
    }
}
