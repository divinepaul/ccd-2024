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
import java.util.List;

import java.util.stream.Collectors;


/**
 * Class to represent chessboard. Chessboard is made from squares.
 * It is setting the squers of chessboard and sets the pieces(pawns)
 * witch the owner is current player on it.
 */
public class Chessboard {

    public final ArrayList<HexCell> cells = new ArrayList<HexCell>();

    public final int size = 9;
    public final int triSize;

    public static final int top = 0;
    public static final int bottom = 7;
    public HexCell activeHexCell;
    /**
     * Chessboard class constructor
     * 
     * @param settings      reference to Settings class object for this chessboard
     * @param moves_history reference to Moves class object for this chessboard
     */
    public Chessboard(Settings settings, Moves moves_history) {
        this.triSize = 3 * size - 2;

        // generate all cells
        for (int a = 0; a < triSize; a++) {
            for (int b = 0; b < triSize - a; b++) {
                cells.add(new HexCell(a, b, triSize - a - b - 1));
            }
        }

    }

    public int getSize() {
        return size;
    }

    public int getTriSize() {
        return triSize;
    }

    public List<HexCell> getCells() {
        return cells;
    }

    List<HexCell> getRowA(int a) {
        return cells.stream().filter(cell -> cell.a == a).toList();
    }

    List<HexCell> getRowB(int b) {
        return cells.stream().filter(cell -> cell.b == b).toList();
    }

    List<HexCell> getRowC(int c) {
        return cells.stream().filter(cell -> cell.c == c).toList();
    }

    public List<HexCell> getNeighbours(){
        List<HexCell> neighbours = new ArrayList<HexCell>();
        // TODO: implement get neighbours
        return  neighbours;
    }

    @Override
    public String toString() {
        return this.cells.stream().map(c -> "(" + c.a + "|" + c.b + "|" + c.c + ")").collect(Collectors.joining(", "));
    }

    /**
     * Method setPieces on begin of new game or loaded game
     * 
     * @param places  string with pieces to set on chessboard
     * @param plWhite reference to white player
     * @param plBlack reference to black player
     */
    public void setPieces(Player plWhite, Player plBlack, Player plRed) {
        this.setPieces4NewGame(plWhite, plBlack, plRed);
    }/*--endOf-setPieces--*/

    /**
     *
     */
    private void setPieces4NewGame(Player plWhite, Player plBlack, Player plRed) {

        // this.setFigures4NewGame(0, player, upsideDown);
        // this.setPawns4NewGame(1, player);
        // this.setFigures4NewGame(7, player1, upsideDown);
        // this.setPawns4NewGame(6, player1);
    }


    /**
     * method set Figures in row (and set Queen and King to right position)
     * 
     * @param i          row where to set figures (Rook, Knight etc.)
     * @param player     which is owner of pawns
     * @param upsideDown if true white pieces will be on top of chessboard
     */
    private void setFigures4NewGame(int i, Player player) {
        // TODO: implement.

    }

    /**
     * method set Pawns in row
     * 
     * @param i      row where to set pawns
     * @param player player which is owner of pawns
     */
    private void setPawns4NewGame(int i, Player player) {
        // TODO: implement
    }

    /**
     * method to get reference to cell from given a and b and c integeres
     * 
     * @param a a position on chessboard
     * @param b b position on chessboard
     * @param c c position on chessboard
     * @return reference to searched cell
     */
    public HexCell getHexCell(int a, int b, int c) throws IllegalArgumentException {
        for(HexCell cell: cells){
            if(cell.a == a && cell.b == b && cell.c == c){
                return cell;
            }
        }
        throw new IllegalArgumentException("invalid a,b,c cordinates");
    }

    public void move(HexCell begin, HexCell end) {
        // TODO: implement
    }


    public void redo() {
        // TODO: implement
    }


    public void undo() {
        // TODO: implement
    }


}
