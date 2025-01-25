package jchess.server;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jchess.Game;
import jchess.King;
import jchess.Logging;
import jchess.Pawn;
import jchess.communication.in.JsonDeserializable;
import jchess.communication.in.LobbyCreationAction;
import jchess.communication.in.LobbyJoinAction;
import jchess.communication.in.LobbyStartAction;
import jchess.communication.out.CommGameStart;
import jchess.communication.out.CommLobby;
import jchess.communication.out.SocketMessage;
import jchess.communication.out.SocketMessageType;
import jchess.core.CoreGame;
import jchess.core.CoreLobby;
import jchess.core.CoreModel;
import jchess.core.CoreUser;

import java.io.IOException;
import java.util.Optional;

/**
 * The lobby service is part of the REST API and is responsible for
 * creating new lobbies and joining existing lobbies.
 */
@Path("lobby")
public class LobbyService {
    /**
     * Creates a new lobby object from the provided lobby JSON.<br>
     * <b>URI</b><br>
     * {@code /3chess/api/lobby/create}<br>
     * <b>Responses</b>
     * <ul>
     *     <li>{@code 200}: On success, returns the new lobby object.</li>
     *     <li>{@code 400}: If a lobby with the same name already exists.</li>
     *     <li>{@code 400}: If the lobby name is blank</li>
     *     <li>{@code 405}: If the provided auth string does not fit the user id.</li>
     * </ul>
     *
     * @see LobbyCreationAction expected JSON (in)
     * @see CommLobby expected JSON (out)
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("create")
    public Response createLobby(final String data) {
        Logging.logIncoming("POST /api/lobby/create: " + data);

        return JsonDeserializable.deserialize(data, LobbyCreationAction.class)
                .flatMap(RootService::authenticate)
                .flatMap(action -> {
                    if (CoreModel.getModel().findLobby(action.getLobbyName()).isPresent()) {
                        return new Result<>(HttpError.LOBBY_ALREADY_EXISTS);
                    }

                    final CoreUser owner = CoreModel.getModel().getUser(action.getUserId()).get();
                    final CoreLobby lobby = new CoreLobby(action.getLobbyName(), owner);
                    CoreModel.getModel().addLobby(lobby);
                    return new Result<>(new CommLobby(lobby));
                })
                .toResponse(RootService::ok);
    }

    /**
     * Creates a new lobby object from the provided lobby JSON.<br>
     * <b>URI</b><br>
     * {@code /3chess/api/lobby/create}<br>
     * <b>Responses</b>
     * <ul>
     *     <li>{@code 200}: On success, returns the lobby object updated to incorporate the user.</li>
     *     <li>{@code 400}: If the lobby name is blank.</li>
     *     <li>{@code 400}: If the lobby is already full.</li>
     *     <li>{@code 404}: If no lobby with a matching name exists.</li>
     *     <li>{@code 405}: If the provided auth string does not fit the user id.</li>
     * </ul>
     *
     * @see LobbyJoinAction expected JSON (in)
     * @see CommLobby expected JSON (out)
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("join")
    public Response joinLobby(final String data) {
        Logging.logIncoming("POST /api/lobby/join: " + data);

        return JsonDeserializable.deserialize(data, LobbyJoinAction.class)
                .flatMap(RootService::authenticate)
                .flatMap(action -> {
                    final Optional<CoreLobby> optLobby = CoreModel.getModel().findLobby(action.getLobbyName());
                    if (optLobby.isEmpty()) {
                        return new Result<>(HttpError.LOBBY_NOT_FOUND);
                    }

                    final CoreLobby lobby = optLobby.get();

                    if (lobby.getUsers().size() == 3) {
                        return new Result<>(HttpError.LOBBY_FULL);
                    }

                    final CoreUser user = CoreModel.getModel().getUser(action.getUserId()).get();
                    lobby.addUser(user);

                    final CommLobby commLobby = new CommLobby(lobby);
                    LobbySocket.multicast(lobby, new SocketMessage(commLobby, SocketMessageType.LOBBY_UPDATE));
                    return new Result<>(commLobby);
                }).toResponse(RootService::ok);
    }

    /**
     * Starts a new game with the players in the lobby.<br>
     * <b>URI</b>
     * {@code /3chess/api/lobby/start}
     * <b>Responses</b>
     * <ul>
     *     <li>{@code 200}: On success, returns the created game object.</li>
     *     <li>{@code 400}: If the lobby is not full.</li>
     *     <li>{@code 404}: If no lobby with a matching id exists.</li>
     *     <li>{@code 405}: If the provided auth string does not fit the user id or the user is not the lobby owner.</li>
     * </ul>
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("start")
    public Response startGame(final String data) {
        Logging.logIncoming("POST /api/lobby/start: " + data);

        return JsonDeserializable.deserialize(data, LobbyStartAction.class)
                .flatMap(RootService::authenticate)
                .flatMap(action -> Result.fromOptional(CoreModel.getModel().getLobby(action.getLobbyId()), HttpError.LOBBY_NOT_FOUND)
                        .test(lobby -> lobby.getOwner().getId().equals(action.getUserId()), HttpError.NOT_THE_OWNER))
                .test(lobby -> lobby.getUsers().size() == 3, HttpError.LOBBY_NOT_FULL)
                .map(lobby -> {
                    final CoreGame game = new CoreGame(lobby);
                    initGame(game.getGame());
                    CoreModel.getModel().addGame(game);
                    CoreModel.getModel().removeLobby(lobby);

                    final CommGameStart commGameStart = new CommGameStart(game);
                    final String message = new SocketMessage(commGameStart, SocketMessageType.GAME_START).jsonEncode();
                    lobby.getSessions().forEach(session -> {
                        session.getAsyncRemote().sendText(commGameStart.jsonEncode(),
                                result -> {
                                    try {
                                        session.close();
                                    } catch (final IOException e) {
                                        // TODO log
                                        e.printStackTrace();
                                    }
                                });
                    });
                    return commGameStart;
                })
                .toResponse(RootService::ok);
    }

    // TODO remove this once the actual game is done on the backend
    void initGame(final Game game) {
        game.getChessboard().getHexCell(11, 2, 11).setPiece(new King(game.getChessboard(), game.getPlayerWhite()));
        game.getChessboard().getHexCell(2, 11, 11).setPiece(new King(game.getChessboard(), game.getPlayerBlack()));
        game.getChessboard().getHexCell(11, 11, 2).setPiece(new King(game.getChessboard(), game.getPlayerRed()));

        game.getChessboard().getHexCell(10, 2, 12).setPiece(new Pawn(game.getChessboard(), game.getPlayerWhite()));
        game.getChessboard().getHexCell(2, 12, 10).setPiece(new Pawn(game.getChessboard(), game.getPlayerBlack()));
        game.getChessboard().getHexCell(12, 10, 2).setPiece(new Pawn(game.getChessboard(), game.getPlayerRed()));
    }
}
