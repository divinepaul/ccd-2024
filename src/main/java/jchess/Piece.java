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
 * Class to represent a piece (any kind) - this class should be extended to
 * represent pawn, bishop etc.
 */
public abstract class Piece {

    private final Chessboard chessboard; // <-- this relations isn't in class diagram, but it's necessary :/
    private HexCell cell;
    private final Player player;
    private final PieceType type;

    Piece(Chessboard chessboard, Player player, PieceType type) {
        this.chessboard = chessboard;
        this.player = player;
        this.type = type;
    }

    abstract public ArrayList<HexCell> allMoves();

    /**
     * Method to check if a piece can move to a cell
     * 
     * @param target
     * @return true if a piece can move to a square
     */
    boolean canMoveTo(HexCell target) {
        ArrayList<HexCell> moves = this.allMoves();
        for (HexCell cell : moves) {
            if (cell.equals(target)) {
                return true;
            }
        }
        return false;
    }

    public PieceType getType() {
        return this.type;
    }

    public HexCell getPosition() {
        return this.cell;
    }

    public HexCell getCell() {
        return this.cell;
    }

    public void setCell(HexCell cell) {
        this.cell = cell;
    }

    public void setPosition(HexCell cell) {
        if (canMoveTo(cell)) {
            this.cell = cell;
        }
    }

    public Player getPlayer() {
        return this.player;
    }

    public String getNotation() {
        return this.type.notation;
    }

}
