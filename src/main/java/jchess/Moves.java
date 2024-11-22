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
import java.util.Stack;

/** Class representing the players moves, it's also checking
 * that the moves taken by player are correct.
 * All moves which was taken by current player are saving as List of Strings
 * The history of moves is printing in a table
 * @param game The current game
 */
public class Moves 
{

    protected ArrayList<Move> moves = new ArrayList<Move>();
    private Move lastMove;

    enum castling
    {
        none, shortCastling, longCastling
    }

    Moves(Game game)
    {
        super();
    }

    public void draw()
    {
    }

    protected void addCastling(String move)
    {
        // this.move.remove(this.move.size() - 1);//remove last element (move of Rook)
        // this.move.add(move);//add new move (O-O or O-O-O)
    }


    public void addMove(Move move)
    {
        moves.add(move);
    }
    

    public ArrayList<Move> getMoves(Player player)
    {
        ArrayList<Move> playerMoves = new ArrayList<Move>();
        for(Move move: moves){
            if(move.player.name == player.name){
                playerMoves.add(move);
            }
        }
        return playerMoves;
    }
    public ArrayList<String> getStringMovesPerPlayer(Player player){
        ArrayList<String> stringMoves = new ArrayList<String>();
        for(Move move: moves){
            if(move.player.name == player.name){
                stringMoves.add(move.toString());
            }
        }
        return stringMoves;
    }

    public synchronized Move getLastMoveFromHistory()
    {
        return moves.get(moves.size()-1);
    }
    
    // public synchronized Move getNextMoveFromHistory()
    // {
    //     // TODO: implement this ?
    //     // try
    //     // {
    //     //     Move next = this.moveForwardStack.get(this.moveForwardStack.size() - 1);
    //     //     return next;
    //     // }
    //     // catch (java.lang.ArrayIndexOutOfBoundsException exc)
    //     // {
    //     //     return null;
    //     // }
    // }

    public void undo()
    {
        // TODO: implement this 
    }

    public void redo()
    {
        // TODO: implement this 
    }

    /** Method with is checking is the move is correct
     * @param move String which in is capt player move
     * @return boolean 1 if the move is correct, else 0
     */
    static public boolean isMoveCorrect(String move)
    {
        // TODO: implement this
        return true;
    }

    // public void addMoves(ArrayList<String> list)
    // {
    //     for (String singleMove : list)
    //     {
    //         if (isMoveCorrect(singleMove))
    //         {
    //             this.addMove(singleMove);
    //         }
    //     }
    // }

}
