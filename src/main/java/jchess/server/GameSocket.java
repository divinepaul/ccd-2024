package jchess.server;

import jakarta.websocket.CloseReason;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import jchess.Logging;
import jchess.core.CoreGame;
import jchess.core.CoreModel;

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
                    return game;
                });

        if (result.isOk()) {
            this.close(session, new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, result.getError().message));
        }
    }

    @OnClose
    public void onClosed(final Session session, @PathParam("id") final String id) {
        Logging.logIncoming("WS CLOSED /socket/lobby/" + id);
    }
}
