package jchess.server;

import jakarta.websocket.CloseReason;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import jchess.Logging;
import jchess.communication.out.SocketMessage;
import jchess.core.CoreLobby;
import jchess.core.CoreModel;

import java.io.IOException;

@ServerEndpoint("/socket/lobby/{id}")
public class LobbySocket {
    @OnOpen
    public void onOpen(final Session session, @PathParam("id") final String id) {
        Logging.logIncoming("/socket/lobby/" + id + " (websocket opened)");

        final Result<CoreLobby> result = RootService.parseId(id, HttpError.LOBBY_NOT_FOUND)
                .map(lobbyId -> CoreModel.getModel().getLobby(lobbyId))
                .flatMap(lobby -> Result.fromOptional(lobby, HttpError.LOBBY_NOT_FOUND))
                .map(lobby -> {
                    lobby.addSession(session);
                    return lobby;
                });

        if (!result.isOk()) {
            close(session, new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, result.getError().message));
        }
    }

    public static void multicast(final CoreLobby lobby, final SocketMessage json) {
        for (final Session session : lobby.getSessions()) {
            session.getAsyncRemote().sendText(json.jsonEncode());
        }
    }

    private static void close(final Session session, final CloseReason reason) {
        try {
            session.close(reason);
        } catch (final IOException e) {
            // TODO: log this
        }
    }
}
