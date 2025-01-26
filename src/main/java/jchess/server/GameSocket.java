package jchess.server;

import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import jchess.Logging;
import jchess.communication.out.CommGame;
import jchess.communication.out.SocketMessage;
import jchess.communication.out.SocketMessageType;
import jchess.core.CoreGame;
import jchess.core.CoreModel;

/**
 * This websocket propagates game updates.
 * <b>URI</b>
 * {@code 3chess/socket/game/{id}}
 * <b>Messages</b>
 * The websocket sends the following {@link SocketMessage}s.
 * <ul>
 *     <li>GAME_UPDATE|CommGame</li>
 *     <li>GAME_OVER|CommGameEnd</li>
 * </ul>
 *
 * @see CommGame
 * @see jchess.communication.out.CommGameEnd
 */
@ServerEndpoint("/socket/game/{id}")
public class GameSocket extends Websocket {
    @OnOpen
    public void onOpen(final Session session, @PathParam("id") final String id) {
        Logging.logIncoming("WS OPENED /socket/game/" + id);
        final Result<CoreGame> result = RootService.parseId(id, HttpError.GAME_NOT_FOUND)
                .map(gameId -> CoreModel.getModel().getGame(gameId))
                .flatMap(game -> Result.fromOptional(game, HttpError.GAME_NOT_FOUND))
                .map(game -> {
                    game.addSession(session);
                    session.getAsyncRemote().sendText(new SocketMessage(new CommGame(game), SocketMessageType.GAME_START).jsonEncode());
                    return game;
                });

        if (!result.isOk()) {
            this.close(session, new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, result.getError().message));
        }
    }

    @OnClose
    public void onClosed(final Session session, @PathParam("id") final String id) {
        Logging.logIncoming("WS CLOSED /socket/lobby/" + id);
    }

    public static void multicast(final CoreGame game, final SocketMessage json) {
        Logging.logOutgoing("WS SEND MSG /socket/lobby/" + game.getId() + ": " + json.jsonEncode());

        for (final Session session : game.getSessions()) {
            session.getAsyncRemote().sendText(json.jsonEncode());
        }
    }
}
