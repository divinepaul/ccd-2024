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

public class King extends Piece {

    public King(final Player player) {
        super(player, PieceType.KING);
    }

    @Override
    public boolean reachable(final RelativePosition relativePosition, final Predicate<RelativePosition> isOccupied) {
        int diff = Math.abs(relativePosition.deltaBase());
        diff += Math.abs(relativePosition.deltaLeft());
        diff += Math.abs(relativePosition.deltaRight());

        return diff == 2 || reachableOutskirt(relativePosition);
    }

    @Override
    void onMove(final HexCell oldCell, final HexCell newCell) {
        // nothing to do
    }

    private boolean reachableOutskirt(final RelativePosition relativePosition) {
        if (Math.abs(relativePosition.deltaBase()) == 2 && Math.abs(relativePosition.deltaRight()) == 1 && Math.abs(relativePosition.deltaLeft()) == 1) {
            return true;
        }
        if (Math.abs(relativePosition.deltaBase()) == 1 && Math.abs(relativePosition.deltaRight()) == 2 && Math.abs(relativePosition.deltaLeft()) == 1) {
            return true;
        }
        return Math.abs(relativePosition.deltaBase()) == 1 && Math.abs(relativePosition.deltaRight()) == 1 && Math.abs(relativePosition.deltaLeft()) == 2;
    }
}
