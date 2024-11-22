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

    public static short value = 3;

    Knight(Chessboard chessboard, Player player) {
        super(chessboard, player);// call initializer of super type: Piece
        this.type = PieceType.KNIGHT;
    }

    /**
     * Annotation to superclass Piece changing pawns location
     * 
     * @return ArrayList with new possition of pawn
     */
    @Override
    public ArrayList<HexCell> allMoves() {
        ArrayList<HexCell> list = new ArrayList<HexCell>();
        // TODO: implment this
        return list;
    }

    @Override
    public String getNotation() {
        return "N";
    }
}
