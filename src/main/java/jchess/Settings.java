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
 * Class representings game settings available for the current player
 */
public class Settings {
    private final Player playerWhite;
    private final Player playerBlack;
    private final Player playerRed;
    
    public Settings(final CoreUser userWhite, final CoreUser userBlack, final CoreUser userRed) {
        this.playerWhite = new Player(userWhite, Color.WHITE);
        this.playerBlack = new Player(userBlack, Color.BLACK);
        this.playerRed = new Player(userRed, Color.RED);
    }

    public Player getPlayer(final Color color) {
        if (color == Color.WHITE) {
            return playerWhite;
        } else if (color == Color.BLACK) {
            return playerBlack;
        } else {
            return playerRed;
        }
    }
}
