package jchess.server;

import com.google.gson.JsonObject;

import java.math.BigInteger;
import java.util.Optional;

public final class ApiUtil {
    private ApiUtil() {
        // disable constructor
    }

    static RequestConfig newUserCreateRequest(final String name) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("userName", name);

        return new RequestConfig(RequestMethod.POST, UserServiceTest.USER_CREATE, Optional.of(jsonObject));
    }

    static RequestConfig newUserGetRequest(final Object id) {
        return new RequestConfig(RequestMethod.GET, String.format(UserServiceTest.USER_GET, id), Optional.empty());
    }

    static RequestConfig newLobbyCreateRequest(final TestAuthUser user, final String lobbyName) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("userId", user.getId());
        jsonObject.addProperty("auth", user.getAuth());
        jsonObject.addProperty("lobbyName", lobbyName);

        return new RequestConfig(RequestMethod.POST, LobbyServiceTest.LOBBY_CREATE, Optional.of(jsonObject));
    }

    static RequestConfig newLobbyJoinRequest(final TestAuthUser user, final String lobbyName) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("userId", user.getId());
        jsonObject.addProperty("auth", user.getAuth());
        jsonObject.addProperty("lobbyName", lobbyName);

        return new RequestConfig(RequestMethod.POST, LobbyServiceTest.LOBBY_JOIN, Optional.of(jsonObject));
    }

    static RequestConfig newLobbyStartRequest(final TestAuthUser user, final BigInteger lobbyId) {
        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("userId", user.getId());
        jsonObject.addProperty("auth", user.getAuth());
        jsonObject.addProperty("lobbyId", lobbyId);

        return new RequestConfig(RequestMethod.POST, LobbyServiceTest.LOBBY_START, Optional.of(jsonObject));
    }

    static RequestConfig newMoveSearchRequest(final TestAuthUser user, final BigInteger gameId, final TestCellPosition origin) {
        final JsonObject cell = new JsonObject();
        cell.addProperty("a", origin.getA());
        cell.addProperty("b", origin.getB());
        cell.addProperty("c", origin.getC());

        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("userId", user.getId());
        jsonObject.addProperty("auth", user.getAuth());
        jsonObject.addProperty("gameId", gameId);
        jsonObject.add("cell", cell);

        return new RequestConfig(RequestMethod.POST, GameServiceTest.MOVE_SEARCH, Optional.of(jsonObject));
    }

    static RequestConfig newMoveSelectRequest(final TestAuthUser user, final BigInteger gameId, final TestCellPosition origin, final TestCellPosition target) {
        final JsonObject from = new JsonObject();
        from.addProperty("a", origin.getA());
        from.addProperty("b", origin.getB());
        from.addProperty("c", origin.getC());

        final JsonObject to = new JsonObject();
        to.addProperty("a", target.getA());
        to.addProperty("b", target.getB());
        to.addProperty("c", target.getC());

        final JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("userId", user.getId());
        jsonObject.addProperty("auth", user.getAuth());
        jsonObject.addProperty("gameId", gameId);
        jsonObject.add("origin", from);
        jsonObject.add("target", to);

        return new RequestConfig(RequestMethod.POST, GameServiceTest.MOVE_SELECT, Optional.of(jsonObject));
    }
}