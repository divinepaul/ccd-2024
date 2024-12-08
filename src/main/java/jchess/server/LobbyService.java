package jchess.server;

import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import jchess.communication.in.JsonDeserializable;
import jchess.communication.in.LobbyCreationAction;
import jchess.communication.in.LobbyJoinAction;
import jchess.communication.out.CommLobby;
import jchess.core.CoreLobby;
import jchess.core.CoreModel;
import jchess.core.CoreUser;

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
    @Path("create")
    public Response createLobby(final String data) {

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
     *     <li>{@code 400}: If the lobby name is blank</li>
     *     <li>{@code 404}: If no lobby with a matching name exists.</li>
     *     <li>{@code 405}: If the provided auth string does not fit the user id.</li>
     * </ul>
     *
     * @see LobbyJoinAction expected JSON (in)
     * @see CommLobby expected JSON (out)
     */
    @POST
    @Path("join")
    public Response joinLobby(final String data) {
        return JsonDeserializable.deserialize(data, LobbyJoinAction.class)
                .flatMap(RootService::authenticate)
                .flatMap(action -> {
                    final Optional<CoreLobby> lobby = CoreModel.getModel().findLobby(action.getLobbyName());
                    if (lobby.isEmpty()) {
                        return new Result<>(HttpError.LOBBY_NOT_FOUND);
                    }

                    final CoreUser user = CoreModel.getModel().getUser(action.getUserId()).get();
                    lobby.get().getUsers().add(user);
                    return new Result<>(new CommLobby(lobby.get()));
                }).toResponse(RootService::ok);
    }
}
