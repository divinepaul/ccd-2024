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

import java.io.Serializable;
import java.util.Objects;

/**
 * Class representing the player in the game
 */
public class Player implements Serializable {
    private final CoreUser user;
    private final Color color;

    boolean goDown;

    public Player(final CoreUser user, final Color color) {
        this.user = user;
        this.color = color;
    }

    public CoreUser getUser() {
        return this.user;
    }

    public Color getColor() {
        return this.color;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof final Player player)) {
            return false;
        }

        return Objects.equals(this.user, player.user) && this.color == player.color;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.user, this.color);
    }

}
