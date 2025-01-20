package jchess.server;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jchess.Logging;
import jchess.communication.in.JsonDeserializable;
import jchess.communication.in.MoveSearchAction;
import jchess.communication.in.PieceMoveAction;
import jchess.communication.out.CommGameUpdate;
import jchess.communication.out.CommPossibleMoves;
import jchess.core.CoreGame;
import jchess.core.CoreModel;

import java.util.List;
import java.util.Optional;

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
     *     <li>{@code 405}: If the provided auth string does not fit the user id or the user is not the active user.</li>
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
        // TODO implement
        JsonDeserializable.deserialize(data, MoveSearchAction.class);
        final CommPossibleMoves out = null;
        return Response.ok().build();
    }

    /**
     * Updates the game based on the move made and informs all players of the new game state.
     * <b>URI</b>
     * {@code /3chess/api/game/moves/select}
     * <b>Responses</b>
     * <ul>
     *     <li>{@code 200}: On success, returns game update.</li>
     *     <li>{@code 400}: If the player does not have a piece at the provided origin cell.</li>
     *     <li>{@code 400}: If the move from origin to target is not a valid move for the given piece.</li>
     *     <li>{@code 404}: If no game with a matching id exists.</li>
     *     <li>{@code 405}: If the provided auth string does not fit the user id or the user is not the active user.</li>
     * </ul>
     *
     * @see PieceMoveAction expected JSON (in)
     * @see CommGameUpdate expected JSON (out)
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("moves/select")
    public Response selectMove(final String data) {
        Logging.logIncoming("POST /api/game/moves/select");

        return JsonDeserializable.deserialize(data, PieceMoveAction.class)
                .flatMap(RootService::authenticate)
                .flatMap(action -> {
                    final Optional<CoreGame> optGame = CoreModel.getModel().getGame(action.getGameId());

                    return Result.fromOptional(optGame, HttpError.GAME_NOT_FOUND);
                    // TODO check if piece can be moved
                })
                .map(game -> new CommGameUpdate(game, List.of(), List.of(), List.of(), 0))
                .toResponse(RootService::ok);
    }
}
