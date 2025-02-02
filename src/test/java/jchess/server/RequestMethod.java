package jchess.server;

import com.google.gson.JsonObject;

import java.net.http.HttpRequest;
import java.util.Optional;
import java.util.function.Function;

public enum RequestMethod {
    GET(optJson -> HttpRequest.BodyPublishers.noBody()),
    POST(optJson -> optJson
            .map(json -> HttpRequest.BodyPublishers.ofString(json.toString()))
            .orElse(HttpRequest.BodyPublishers.noBody()));

    public final Function<Optional<JsonObject>, HttpRequest.BodyPublisher> bodyPublisher;

    RequestMethod(final Function<Optional<JsonObject>, HttpRequest.BodyPublisher> bodyPublisher) {
        this.bodyPublisher = bodyPublisher;
    }
}
