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

public class GameClock implements Runnable {

    private Clock clock1;
    private Clock clock2;
    private Clock clock3;
    private Clock runningClock;
    private Settings settings;
    private Thread thread;
    private Game game;

    GameClock(final Game game) {
        super();
        this.settings = game.getSettings();
        final int time = this.settings.getTimeForGame();
        this.clock1 = new Clock(time, this.settings.getPlayer(Color.WHITE));// white player clock
        this.clock2 = new Clock(time, this.settings.getPlayer(Color.BLACK));// black player clock
        this.clock3 = new Clock(time, this.settings.getPlayer(Color.RED));// red player clock
        this.runningClock = this.clock1;// running/active clock
        this.game = game;

        this.thread = new Thread(this);
        if (this.settings.getTimeForGame() > 0) {
            thread.start();
        }
    }

    /**
     * Method to init game clock
     */
    public void start() {
        this.thread.start();
    }

    /**
     * Method to stop game clock
     */
    public void stop() {
        this.runningClock = null;

        try {// block this thread
            this.thread.wait();
        } catch (java.lang.InterruptedException exc) {
            System.out.println("Error blocking thread: " + exc);
        } catch (java.lang.IllegalMonitorStateException exc1) {
            System.out.println("Error blocking thread: " + exc1);
        }
    }

    /**
     * Method of swiching the players clocks
     */
    public void switch_clocks() {
        /*
         * in documentation this method is called 'switch', but it's restricted name
         * to switch block (in pascal called "case") - this've to be repaired in
         * documentation by Wąsu:P
         */
        if (this.runningClock == this.clock1) {
            this.runningClock = this.clock2;
        } else {
            this.runningClock = this.clock1;
        }
    }

    /**
     * Method with is running the time on clock
     */
    public void run() {
        while (true) {
            if (this.runningClock != null) {
                if (this.runningClock.decrement()) {
                    try {
                        thread.sleep(1000);
                    } catch (InterruptedException e) {
                        System.out.println("Some error in gameClock thread: " + e);
                    }
                    // if(this.game.blockedChessboard)
                    // this.game.blockedChessboard = false;
                }
                if (this.runningClock != null && this.runningClock.get_left_time() == 0) {
                    this.timeOver();
                }
            }
        }
    }

    /**
     * Method of checking is the time of the game is not over
     */
    private void timeOver() {
        // TODO: implement this properly.
        String color = new String();
        if (this.clock1.get_left_time() == 0) {// Check which player win
            color = this.clock2.getPlayer().getColor().toString();
        } else if (this.clock2.get_left_time() == 0) {
            color = this.clock1.getPlayer().getColor().toString();
        } else {// if called in wrong moment
            System.out.println("Time over called when player got time 2 play");
        }
        this.game.endGame("Time is over! " + color + " player win the game.");
        this.stop();

        // JOptionPane.showMessageDialog(this, "koniec czasu");
    }
}
