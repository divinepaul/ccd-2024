package jchess.core;

import jchess.Game;

import java.util.List;

// TODO 2nd milestone: is this composition of game within game good/useful/necessary? what are we gaining from this? maybe we can find a better solution...
public class CoreGame extends CoreObject {
    private final Game game;
    private final List<CoreUser> users;

    public CoreGame(final CoreLobby lobby) {
        this.users = lobby.getUsers();
        this.game = new Game(this.users, 100);
    }

    public CoreUser getActiveUser() {
        return this.game.getActivePlayer().getUser();
    }

    public List<CoreUser> getUsers() {
        return this.users;
    }

    public Game getGame() {
        return this.game;
    }
}
