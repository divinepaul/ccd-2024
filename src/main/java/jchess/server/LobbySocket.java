package jchess.server;

import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import jchess.Logging;
import jchess.communication.out.SocketMessage;
import jchess.core.CoreLobby;
import jchess.core.CoreModel;

/**
 * This websocket propagates lobby updates.
 * <b>URI</b>
 * {@code 3chess/socket/lobby/{id}}
 * <b>Messages</b>
 * The websocket sends the following {@link SocketMessage}s.
 * <ul>
 *     <li>LOBBY_UPDATE|CommLobby</li>
 *     <li>GAME_START|CommGameStart</li>
 * </ul>
 *
 * @see jchess.communication.out.CommLobby
 * @see jchess.communication.out.CommGameStart
 */
@ServerEndpoint("/socket/lobby/{id}")
public class LobbySocket extends Websocket {
    @OnOpen
    public void onOpen(final Session session, @PathParam("id") final String id) {
        Logging.logIncoming("WS OPENED /socket/lobby/" + id);

        final Result<CoreLobby> result = RootService.parseId(id, HttpError.LOBBY_NOT_FOUND)
                .map(lobbyId -> CoreModel.getModel().getLobby(lobbyId))
                .flatMap(lobby -> Result.fromOptional(lobby, HttpError.LOBBY_NOT_FOUND))
                .map(lobby -> {
                    session.setMaxIdleTimeout(120_000);
                    lobby.addSession(session);
                    return lobby;
                });

        if (!result.isOk()) {
            this.close(session, new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, result.getError().message));
        }
    }

    @OnClose
    public void onClosed(final Session session, @PathParam("id") final String id) {
        Logging.logIncoming("WS CLOSED /socket/lobby/" + id);
    }

    public static void multicast(final CoreLobby lobby, final SocketMessage json) {
        Logging.logOutgoing("WS SEND MSG /socket/lobby/" + lobby.getId() + ": " + json.jsonEncode());

        for (final Session session : lobby.getSessions()) {
            session.getAsyncRemote().sendText(json.jsonEncode());
        }
    }
}
