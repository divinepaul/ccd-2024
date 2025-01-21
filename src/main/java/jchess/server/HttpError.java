package jchess.server;

import jakarta.json.Json;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

public enum HttpError {
    // user endpoints
    USER_DOES_NOT_EXIST(Response.Status.NOT_FOUND),
    USER_ALREADY_EXISTS(Response.Status.BAD_REQUEST, "A user with the same name already exists."),
    // lobby responses
    LOBBY_NOT_FOUND(Response.Status.NOT_FOUND),
    LOBBY_ALREADY_EXISTS(Response.Status.BAD_REQUEST, "A lobby with the same name already exists."),
    LOBBY_FULL(Response.Status.BAD_REQUEST, "The lobby is already full."),
    NOT_THE_OWNER(Response.Status.UNAUTHORIZED, "This action requires the user to be the owner of the lobby."),
    LOBBY_NOT_FULL(Response.Status.BAD_REQUEST, "The lobby is not full yet."),
    // game responses
    GAME_NOT_FOUND(Response.Status.NOT_FOUND),
    NOT_YOUR_TURN(Response.Status.BAD_REQUEST, "This client can currently not issue this request as its not this client's turn."),
    INVALID_MOVE(Response.Status.BAD_REQUEST, "The requested move is invalid."),
    // general
    AUTHENTICATION_FAILED(Response.Status.UNAUTHORIZED),
    BAD_JSON_SYNTAX(Response.Status.BAD_REQUEST, "The provided body cannot be parsed as JSON or is missing required fields."),
    MISSING_JSON_VALUE(Response.Status.BAD_REQUEST, "The provided body is a valid JSON but is missing a required field.");

    public final Response.Status status;
    public final String message;

    HttpError(final Response.Status status) {
        this(status, "");
    }

    HttpError(final Response.Status status, final String message) {
        this.status = status;
        this.message = createErrorJson(message);
    }

    public Response newResponse() {
        return Response.status(this.status)
                .entity(this.message)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    public static String createErrorJson(final String message) {
        return Json.createObjectBuilder().add("reason", message).build().toString();
    }
}
