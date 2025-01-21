package jchess.server;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jchess.Logging;
import jchess.communication.bidirectional.CellPosition;
import jchess.communication.in.JsonDeserializable;
import jchess.communication.in.MoveSearchAction;
import jchess.communication.in.PieceMoveAction;
import jchess.communication.out.CommGame;
import jchess.communication.out.CommPossibleMoves;
import jchess.communication.out.SocketMessage;
import jchess.communication.out.SocketMessageType;
import jchess.core.CoreGame;
import jchess.core.CoreModel;

import java.math.BigInteger;
import java.util.List;

/**
 * The game service is part of the REST API and is responsible for
 * handling player actions.
 */
@Path("game")
public class GameService {
    /**
     * Determines all possible moves.
     * <b>URI</b>
     * {@code /3chess/api/game/moves/select}
     * <b>Responses</b>
     * <ul>
     *     <li>{@code 200}: On success, returns possible moves.</li>
     *     <li>{@code 400}: If the provided user is not the game's active user.</li>
     *     <li>{@code 405}: If the provided auth string does not fit the user id.</li>
     * </ul>
     *
     * @see MoveSearchAction expected JSON (in)
     * @see CommPossibleMoves expected JSON (out)
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("moves/search")
    public Response searchMoves(final String data) {
        Logging.logIncoming("POST /api/game/moves/search");

        return JsonDeserializable.deserialize(data, MoveSearchAction.class)
                .flatMap(RootService::authenticate)
                .flatMap(action -> Result.fromOptional(CoreModel.getModel().getGame(action.getGameId())
                                .map(game -> new GameActionWrapper<>(action, game)),
                        HttpError.GAME_NOT_FOUND))
                .test(wrapper -> {
                    final BigInteger activeUserId = wrapper.game().getActiveUser().getId();
                    final BigInteger userId = wrapper.action().getUserId();

                    return userId.equals(activeUserId);
                }, HttpError.NOT_YOUR_TURN)
                .map(wrapper -> {
                    final CellPosition origin = wrapper.action().getCell();
                    final List<CellPosition> targets = wrapper.game().getPossibleMoves(origin).stream()
                            .map(CellPosition::new)
                            .toList();

                    return new CommPossibleMoves(origin, targets);
                })
                .toResponse(RootService::ok);
    }

    /**
     * Updates the game based on the move made and sends an updated snapshot to all players via the game socket.
     * <b>URI</b>
     * {@code /3chess/api/game/moves/select}
     * <b>Responses</b>
     * <ul>
     *     <li>{@code 200}: On success, returns game update.</li>
     *     <li>{@code 400}: If the player does not have a piece at the provided origin cell.</li>
     *     <li>{@code 400}: If the move from origin to target is not a valid move for the given piece.</li>
     *     <li>{@code 400}: If the provided user is not the game's active user.</li>
     *     <li>{@code 404}: If no game with a matching id exists.</li>
     *     <li>{@code 405}: If the provided auth string does not fit the user id or the user is not the active user.</li>
     * </ul>
     *
     * @see PieceMoveAction expected JSON (in)
     * @see CommGame expected JSON (out)
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("moves/select")
    public Response selectMove(final String data) {
        Logging.logIncoming("POST /api/game/moves/select");

        return JsonDeserializable.deserialize(data, PieceMoveAction.class)
                .flatMap(RootService::authenticate)
                .flatMap(action -> Result.fromOptional(CoreModel.getModel().getGame(action.getGameId())
                                .map(game -> new GameActionWrapper<>(action, game)),
                        HttpError.GAME_NOT_FOUND))
                .test(wrapper -> {
                    final BigInteger activeUserId = wrapper.game().getActiveUser().getId();
                    final BigInteger userId = wrapper.action().getUserId();

                    return userId.equals(activeUserId);
                }, HttpError.NOT_YOUR_TURN)
                .flatMap(wrapper -> {
                    final boolean successfulMove = wrapper.game().makeMove(wrapper.action().getOrigin(), wrapper.action().getTarget());
                    if (!successfulMove) {
                        return new Result<>(HttpError.INVALID_MOVE);
                    }

                    final CommGame snapshot = new CommGame(wrapper.game());
                    GameSocket.multicast(wrapper.game(), new SocketMessage(snapshot, SocketMessageType.GAME_UPDATE));

                    return new Result<>(snapshot);
                })
                .toResponse(RootService::ok);
    }

    record GameActionWrapper<T>(T action, CoreGame game) {
    }
}
