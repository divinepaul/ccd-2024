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

public class Pawn extends Piece {
    private boolean firstMove = true;

    public Pawn(final Player player) {
        super(player, PieceType.PAWN);
    }

    /**
     * Annotation to superclass Piece changing pawns location
     * 
     * @return ArrayList with new possition of piece
     */
    @Override
    public ArrayList<HexCell> allMoves() {
        ArrayList<HexCell> list = new ArrayList<HexCell>();
        // TODO: implment this
        return list;
    }

    void setMoved() {
        this.firstMove = false;
    }

    /*
     * Reaches all pieces that are to the front-left or front-right of it, except for the first turn
     */
    @Override
    public boolean reachable(final int deltaBase, final int deltaRight, final int deltaLeft, final boolean occupiedByFoe) {
        if (occupiedByFoe) {
            return reachableFoe(deltaBase, deltaRight, deltaLeft);
        }

        return reachableEmpty(deltaBase, deltaRight, deltaLeft);
    }

    private boolean reachableFoe(final int deltaBase, final int deltaRight, final int deltaLeft) {
        return deltaBase == 1 && (deltaRight == -2 || deltaLeft == -2);
    }

    private boolean reachableEmpty(final int deltaBase, final int deltaRight, final int deltaLeft) {
        if (deltaBase == 1 && (deltaRight == -1 || deltaLeft == -1)) {
            return true;
        }
        if (this.firstMove) {
            return deltaBase == 2 && (deltaRight == -2 || deltaLeft == -2);
        }
        return false;
    }
}
