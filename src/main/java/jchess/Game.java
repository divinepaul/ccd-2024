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

import jchess.core.CoreUser;
import jchess.core.MoveOutcome;

import java.util.*;

public class Game {
    private final Settings settings;
    private final Chessboard chessboard;
    private final Map<Player, List<Piece>> capturedPieces;
    private Player activePlayer;

    public Game(final CoreUser userWhite, final CoreUser userBlack, final CoreUser userRed) {
        this.settings = new Settings(userWhite, userBlack, userRed);
        this.capturedPieces = this.initializeCapturedPieces();
        this.chessboard = new Chessboard(this);

        this.activePlayer = this.settings.getPlayer(Color.WHITE);
    }

    public Player getPlayerWhite() {
        return this.settings.getPlayer(Color.WHITE);
    }

    public List<Piece> getCapturedPieces(final Player player) {
        if (this.capturedPieces.containsKey(player)) {
            return this.capturedPieces.get(player);
        }

        return List.of();
    }

    public Player getPlayerBlack() {
        return this.settings.getPlayer(Color.BLACK);
    }

    public Player getPlayerRed() {
        return this.settings.getPlayer(Color.RED);
    }

    public Settings getSettings() {
        return this.settings;
    }

    public Chessboard getChessboard() {
        return this.chessboard;
    }

    /**
     * Method to swich active players after move
     */
    public void switchActivePlayer() {
        if (activePlayer.equals(settings.getPlayer(Color.WHITE))) {
            activePlayer = settings.getPlayer(Color.BLACK);
        } else if (activePlayer.equals(settings.getPlayer(Color.BLACK))) {
            activePlayer = settings.getPlayer(Color.RED);
        } else {
            activePlayer = settings.getPlayer(Color.WHITE);
        }
    }

    /**
     * Method of getting accualy active player
     * 
     * @return player The player which have a move
     */
    public Player getActivePlayer() {
        return this.activePlayer;
    }

    public MoveOutcome makeMove(final HexCell origin, final HexCell target) {
        if (!chessboard.isValidMove(this.activePlayer, origin, target)) {
            return new MoveOutcome(false, null, Optional.empty());
        }

        final Optional<Piece> oldTargetPiece = target.getPiece();
        final Piece movedPiece = origin.getPiece().get();

        target.setPiece(movedPiece);
        origin.removePiece();
        movedPiece.onMove(origin, target);
        oldTargetPiece.ifPresent(piece -> this.capturedPieces.get(activePlayer).add(piece));

        this.switchActivePlayer();
        System.out.println("move made");

        return new MoveOutcome(true, movedPiece, oldTargetPiece);
    }

    private Map<Player, List<Piece>> initializeCapturedPieces() {
        final Map<Player, List<Piece>> capturedPieces = new HashMap<>();
        for (final Color color : Color.values()) {
            final Player player = this.settings.getPlayer(color);
            capturedPieces.put(player, new ArrayList<>());
        }

        return capturedPieces;
    }
}
