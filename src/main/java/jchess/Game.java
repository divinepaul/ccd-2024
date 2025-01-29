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

/**
 * Class responsible for the starts of new games, loading games,
 * saving it, and for ending it.
 * This class is also responsible for appoing player with have
 * a move at the moment
 */
public class Game {

    private final Settings settings;
    private final Chessboard chessboard;
    private Player activePlayer;
    private Moves moves;

    public Game(final CoreUser userWhite, final CoreUser userBlack, final CoreUser userRed) {
        this.moves = new Moves(this);
        settings = new Settings(userWhite, userBlack, userRed);
        this.activePlayer = this.settings.getPlayer(Color.WHITE);
        chessboard = new Chessboard(this.settings, this.moves);
    }

    public Player getPlayerWhite() {
        return this.settings.getPlayer(Color.WHITE);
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

    public Moves getMoves() {
        return this.moves;
    }

    /**
     * Method to Start new game
     *
     */
    public void newGame() {

        // TODO: implement the rest.
        chessboard.setPieces(settings.getPlayer(Color.WHITE), settings.getPlayer(Color.BLACK),
                settings.getPlayer(Color.RED));
        activePlayer = settings.getPlayer(Color.WHITE);
    }

    /**
     * Method to end game
     * 
     * @param message what to show player(s) at end of the game (for example "draw",
     *                "black wins" etc.)
     */
    public void endGame(String message) {
        System.out.println(message);
    }

    /**
     * Method to swich active players after move
     */
    public void switchActivePlayer() {
        if (activePlayer == settings.getPlayer(Color.WHITE)) {
            activePlayer = settings.getPlayer(Color.BLACK);
        } else if (activePlayer == settings.getPlayer(Color.BLACK)) {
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
}
