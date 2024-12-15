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

import java.util.List;

/**
 * Class representings game settings available for the current player
 */
public class Settings {
    private final int timeForGame;
    private final boolean runningGameClock;
    private final boolean timeLimitSet;// tel us if player choose time 4 game or it's infinity
    private Player playerWhite;
    private Player playerBlack;
    private Player playerRed;

    public boolean renderLabels = true;

    public Settings(final List<CoreUser> names, final int timeForGame, final boolean runningGameClock) {
        // temporally
        this.playerWhite = new Player(names.get(0), Color.WHITE);
        this.playerBlack = new Player(names.get(1), Color.BLACK);
        this.playerRed = new Player(names.get(2), Color.RED);
        this.timeLimitSet = false;
        this.timeForGame = timeForGame;
        this.runningGameClock = runningGameClock;
    }

    public Player getPlayer(Color color) {
        if (color == Color.WHITE) {
            return playerWhite;
        } else if (color == Color.BLACK) {
            return playerBlack;
        } else {
            return playerRed;
        }
    }

    /**
     * Method to get game time set by player
     * 
     * @return timeFofGame int with how long the game will leasts
     */
    public int getTimeForGame() {
        return this.timeForGame;
    }

}
