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

import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Class to represent chessboard. Chessboard is made from squares.
 * It is setting the squers of chessboard and sets the pieces(pawns)
 * witch the owner is current player on it.
 */
public class Chessboard {
    private static final String INIT_BOARD = "board.3chess";

    private final int size = 9;

    private final List<HexCell> cells;
    private final Map<Integer, HexCell> aRowIndex = new HashMap<>();
    private final Map<Integer, HexCell> bRowIndex = new HashMap<>();
    private final Map<Integer, HexCell> cRowIndex = new HashMap<>();
    private final int triSize;
    private final Settings settings;

    /**
     * Chessboard class constructor
     *
     * @param settings reference to Settings class object for this chessboard
     */
    public Chessboard(final Settings settings) {
        this.settings = settings;
        this.triSize = 3 * size - 2;

        this.cells = this.initializeBoard();

        final BoardLoader loader;
        try {
            loader = new BoardLoader(this.settings);
            this.setPieces(loader.load(INIT_BOARD));
        } catch (final URISyntaxException e) {
            e.printStackTrace();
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

    public boolean isValidMove(final Player player, final HexCell origin, final HexCell target) {
        if (origin.equals(target)) {
            return false;
        }
        if (origin.getPiece().isEmpty()) {
            return false;
        }
        final Piece piece = origin.getPiece().get();
        if (!piece.getPlayer().equals(player)) {
            return false;
        }
        if (target.isOccupiedByFriendly(player)) {
            return false;
        }
        return piece.canMove(origin, target, this);
    }

    public List<HexCell> getPossibleMoves(final Player player, final HexCell origin) {
        return this.cells.stream()
                .filter(cell -> this.isValidMove(player, origin, cell))
                .toList();
    }

    @Override
    public String toString() {
        return this.cells.stream().map(c -> "(" + c.getA() + "|" + c.getB() + "|" + c.getC() + ")").collect(Collectors.joining(", "));
    }

    public void setPieces(final List<PieceState> pieces) {
        this.cells.forEach(HexCell::removePiece);

        for (final PieceState piece : pieces) {
            final int c = 24 - piece.a() - piece.b();
            final HexCell cell = this.getHexCell(piece.a(), piece.b(), c);
            cell.setPiece(piece.piece());
        }
    }

    /**
     * method to get reference to cell from given a and b and c integers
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

    private List<HexCell> initializeBoard() {
        final List<HexCell> cells = new ArrayList<>();

        for (int a = 0; a < triSize; a++) {
            for (int b = 0; b < triSize - a; b++) {
                final int c = triSize - a - b - 1;

                if (isInBounds(a) && isInBounds(b) && isInBounds(c)) {
                    cells.add(new HexCell(a, b, c));
                }
            }
        }

        return cells;
    }

    private boolean isInBounds(final int index) {
        return index >= 0 && index <= (2 * this.size - 2);
    }
}
