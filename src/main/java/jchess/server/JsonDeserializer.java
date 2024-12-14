package jchess.server;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

public class JsonDeserializer {
    private static final Gson GSON = new Gson();
    
    public static Result<JsonObject> deserialize(final String data) {
        try {
            return new Result<>(GSON.fromJson(data, JsonObject.class));
        } catch (final JsonSyntaxException e) {
            return new Result<>(HttpError.BAD_JSON_SYNTAX);
        }
    }

    public static <T> Result<T> read(final JsonObject json, final String key, final Class<T> clazz) {
        final JsonElement element = json.get(key);
        if (element == null) {
            return new Result<>(HttpError.MISSING_JSON_VALUE);
        }
        try {
            return new Result<>(GSON.fromJson(element, clazz));
        } catch (final JsonSyntaxException e) {
            return new Result<>(HttpError.BAD_JSON_SYNTAX);
        }
    }
}
