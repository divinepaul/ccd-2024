package jchess.server;

import com.google.gson.JsonObject;

import java.util.Optional;

record RequestConfig(RequestMethod method, String url, Optional<JsonObject> body) {
}
