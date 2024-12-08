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
    // general
    AUTHENTICATION_FAILED(Response.Status.UNAUTHORIZED),
    BAD_JSON_SYNTAX(Response.Status.BAD_REQUEST, "The provided body cannot be parsed as JSON."),
    MISSING_JSON_VALUE(Response.Status.BAD_REQUEST, "The provided body is a valid JSON but is missing a required field.");

    private final Response.Status status;
    private final String message;

    HttpError(final Response.Status status) {
        this(status, "");
    }

    HttpError(final Response.Status status, final String message) {
        this.status = status;
        this.message = HttpError.createErrorJson(message);
    }

    public Response newResponse() {
        return Response.status(this.status)
                .entity(this.message)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    private static String createErrorJson(final String reason) {
        return Json.createObjectBuilder().add("reason", reason).build().toString();
    }
}
