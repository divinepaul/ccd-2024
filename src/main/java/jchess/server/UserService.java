package jchess.server;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jchess.Logging;
import jchess.communication.in.JsonDeserializable;
import jchess.communication.in.UserCreationAction;
import jchess.communication.out.CommAuthUser;
import jchess.communication.out.CommUser;
import jchess.core.CoreModel;
import jchess.core.CoreUser;

import java.math.BigInteger;

/**
 * The user service is part of the REST API backend and
 * is responsible for handling user creation and lookup.
 */
@Path("user")
public class UserService {

    /**
     * Gets an existing user object matching {@code {id}}.<br>
     * <b>URI</b><br>
     * {@code /3chess/api/user/{id}}, where id is the id of an existing user object.<br>
     * <b>Responses</b>
     * <ul>
     *     <li>{@code 200}: On success, the body contains the user object as JSON.</li>
     *     <li>{@code 404}: If no user object with a matching ID exists.</li>
     * </ul>
     *
     * @see CommUser expected JSON (out)
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("{id}")
    public Response getUser(final @PathParam("id") String id) {
        Logging.logIncoming("GET /api/user/" + id);

        try {
            final BigInteger userId = BigInteger.valueOf(Long.parseLong(id));
            return CoreModel.getModel()
                    .getUser(userId)
                    .map(user -> RootService.ok(new CommUser(user)))
                    .orElse(HttpError.USER_DOES_NOT_EXIST.newResponse());
        } catch (final NumberFormatException e) {

            return HttpError.USER_DOES_NOT_EXIST.newResponse();
        }
    }

    /**
     * Creates a new user object from the provided user JSON.<br>
     * <b>URI</b><br>
     * {@code /3chess/api/user/create}<br>
     * <b>Responses</b>
     * <ul>
     *     <li>{@code 200}: On success, the body contains the authenticated user object as JSON.</li>
     *     <li>{@code 400}: If a user with the same name already exists.</li>
     * </ul>
     *
     * @see UserCreationAction expected JSON (in)
     * @see CommAuthUser expected JSON (out)
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Path("create")
    public Response createUser(final String data) {
        Logging.logIncoming("POST /api/user/create: " + data);

        return JsonDeserializable.deserialize(data, UserCreationAction.class)
                .flatMap(action -> {
                    if (CoreModel.getModel().findUser(action.getUserName()).isPresent()) {
                        return new Result<>(HttpError.USER_ALREADY_EXISTS);
                    }
                    final CoreUser user = new CoreUser(action.getUserName());
                    CoreModel.getModel().addUser(user);
                    return new Result<>(new CommAuthUser(user));
                })
                .toResponse(RootService::ok);
    }
}
