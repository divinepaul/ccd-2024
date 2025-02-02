package jchess.core;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public final class CoreModel {
    private static final CoreModel INSTANCE = new CoreModel();

    private final CoreContainer<CoreUser> users = new CoreContainer<>();

    private final CoreContainer<CoreLobby> lobbies = new CoreContainer<>();

    private final CoreContainer<CoreGame> games = new CoreContainer<>();

    private CoreModel() {
        // nothing to do
    }

    public static CoreModel getModel() {
        return INSTANCE;
    }

    public Optional<CoreUser> getUser(final BigInteger id) {
        return users.get(id);
    }

    public Optional<CoreLobby> getLobby(final BigInteger id) {
        return lobbies.get(id);
    }

    public Optional<CoreGame> getGame(final BigInteger id) {
        return games.get(id);
    }

    public Optional<CoreUser> findUser(final String username) {
        return users.find(user -> user.getUsername().equals(username));
    }

    public Optional<CoreLobby> findLobby(final String lobbyName) {
        return lobbies.find(lobby -> lobby.getName().equals(lobbyName));
    }

    public boolean addUser(final CoreUser user) {
        return users.add(user);
    }

    public boolean addLobby(final CoreLobby lobby) {
        return lobbies.add(lobby);
    }

    public boolean addGame(final CoreGame game) {
        return games.add(game);
    }

    public boolean removeLobby(final CoreLobby lobby) {
        return lobbies.remove(lobby);
    }

    public boolean removeGame(final CoreGame game) {
        return games.remove(game);
    }

    static class CoreContainer<T extends CoreObject> {
        private final Map<BigInteger, T> coreObjects = new HashMap<>();

        Optional<T> get(final BigInteger id) {
            return Optional.ofNullable(this.coreObjects.get(id));
        }

        Optional<T> find(final Predicate<T> predicate) {
            return coreObjects.values().stream().filter(predicate).findFirst();
        }

        boolean add(final T object) {
            if (this.coreObjects.containsKey(object.getId())) {
                return false;
            }
            coreObjects.put(object.getId(), object);
            return true;
        }

        boolean remove(final T object) {
            return this.coreObjects.remove(object.getId()) != null;
        }
    }
}
