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

    King(Chessboard chessboard, Player player) {
        super(chessboard, player);
        // this.setImages("King-W.png", "King-B.png");
        this.type = PieceType.KING;
        // this.image = imageWhite;
    }

    @Override
    public ArrayList<HexCell> allMoves() {
        ArrayList<HexCell> list = new ArrayList<HexCell>();
        // TODO: implment this
        return list;
    }

    @Override
    public String getNotation(){
        return "K";
    }

    /**
     * Method to check is the king is checked
     * 
     * @return bool true if king is not save, else returns false
     */
    public boolean isChecked() {
        return !isSafe(this.cell);
    }

    /**
     * Method to check is the king is checked or stalemated
     * 
     * @return int 0 if nothing, 1 if checkmate, else returns 2
     */
    public int isCheckmatedOrStalemated() {
        return 0;
    }

    /**
     * Method to check is the king is checked by an opponent
     * 
     * @param s Squere where is a king
     * @return bool true if king is save, else returns false
     */
    private boolean isSafe(HexCell cell) 
    {

        // TODO: implement this.
        return true;
    }

    /**
     * Method to check will the king be safe when move
     * 
     * @return bool true if king is save, else returns false
     */
    public boolean willBeSafeWhenMoveOtherPiece(HexCell sqIsHere, HexCell sqWillBeThere) 
    {

        // TODO: implement this
        return false;
    }
}
