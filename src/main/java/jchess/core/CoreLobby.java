package jchess.core;

import java.util.ArrayList;
import java.util.List;

public class CoreLobby extends CoreObject {
    private final String name;
    private final CoreUser owner;
    private final List<CoreUser> users = new ArrayList<>();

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
}
