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

    private final List<HexCell> cells = new ArrayList<>();

    private final int size = 9;
    private final int triSize;

    /**
     * Chessboard class constructor
     * 
     * @param settings      reference to Settings class object for this chessboard
     * @param moves_history reference to Moves class object for this chessboard
     */
    public Chessboard(final Settings settings, final Moves moves_history) {
        this.triSize = 3 * size - 2;

        // generate all cells
        for (int a = 0; a < triSize; a++) {
            for (int b = 0; b < triSize - a; b++) {
                final int c = triSize - a - b - 1;

                if (isInBounds(a) && isInBounds(b) && isInBounds(c)) {
                    cells.add(new HexCell(a, b, c));
                }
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

    List<HexCell> getRowA(final int a) {
        return cells.stream().filter(cell -> cell.getA() == a).toList();
    }

    List<HexCell> getRowB(final int b) {
        return cells.stream().filter(cell -> cell.getB() == b).toList();
    }

    List<HexCell> getRowC(final int c) {
        return cells.stream().filter(cell -> cell.getC() == c).toList();
    }

    public List<HexCell> getNeighbours(final HexCell cell) {
        return this.cells.stream()
                .filter(cell::isNeighbour)
                .toList();
    }

    @Override
    public String toString() {
        return this.cells.stream().map(c -> "(" + c.getA() + "|" + c.getB() + "|" + c.getC() + ")").collect(Collectors.joining(", "));
    }

    /**
     * Method setPieces on begin of new game or loaded game
     * 
     * @param plWhite reference to white player
     * @param plBlack reference to black player
     * @param plRed   reference to red player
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
     * @param i      row where to set figures (Rook, Knight etc.)
     * @param player which is owner of pawns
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
    public HexCell getHexCell(final int a, final int b, final int c) throws IllegalArgumentException {
        for (final HexCell cell : cells) {
            if (cell.getA() == a && cell.getB() == b && cell.getC() == c) {
                return cell;
            }
        }
        throw new IllegalArgumentException(String.format("[%d, %d, %d] are invalid a,b,c coordinates.", a, b, c));
    }

    private boolean isInBounds(final int index) {
        return index >= 0 && index < (2 * this.size - 2);
    }
}
