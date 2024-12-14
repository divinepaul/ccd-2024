package jchess.core;

import jakarta.websocket.Session;

import java.util.ArrayList;
import java.util.List;

public class CoreLobby extends CoreObject {
    private final String name;
    private final CoreUser owner;
    private final List<CoreUser> users = new ArrayList<>();
    private final List<Session> sessions = new ArrayList<>();

    public CoreLobby(final String name, final CoreUser owner) {
        this.name = name;
        this.owner = owner;
        this.users.add(owner);
    }

    public String getName() {
        return this.name;
    }

    public CoreUser getOwner() {
        return this.owner;
    }

    public List<CoreUser> getUsers() {
        return this.users;
    }

    public void addUser(final CoreUser user) {
        this.users.add(user);
    }

    public List<Session> getSessions() {
        return this.sessions;
    }

    public void addSession(final Session session) {
        this.sessions.add(session);
    }
}
