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
import java.util.Iterator;

/**
 * Class to represent a piece (any kind) - this class should be extended to
 * represent pawn, bishop etc.
 */
public abstract class Piece {

    Chessboard chessboard; // <-- this relations isn't in class diagram, but it's necessary :/
    public HexCell cell;
    public final Player player;
    public PieceType type;

    Piece(Chessboard chessboard, Player player) {
        this.chessboard = chessboard;
        this.player = player;
    }

    public enum PieceType {
        PAWN,
        ROOK,
        KNIGHT,
        BISHOP,
        QUEEN,
        KING,
    }

    abstract public ArrayList<HexCell> allMoves();

    abstract public String getNotation();

    /**
     * Method to check if a piece can move to a cell
     * 
     * @param target
     * @return true if a piece can move to a square
     */
    boolean canMoveTo(HexCell target) {
        ArrayList<HexCell> moves = this.allMoves();
        for (Iterator<HexCell> it = moves.iterator(); it.hasNext();) {
            HexCell sq = (HexCell) it.next();
            // Allove move if the cell the the same.
            if (sq.isEqual(target)) {
                return true;
            }
        }
        return false;
    }

    public HexCell getPosition() {
        return this.cell;
    }

    public void setPosition(HexCell cell) {
        if (canMoveTo(cell)) {
            this.cell = cell;
        }
    }

    public Player getPlayer() {
        return this.player;
    }

}
