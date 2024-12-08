package jchess.communication.in;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import jchess.server.HttpError;
import jchess.server.Result;

public interface JsonDeserializable {
    static <T extends JsonDeserializable> Result<T> deserialize(final String json, final Class<T> clazz) {
        final Gson gson = new Gson();
        try {
            return new Result<>(gson.fromJson(json, clazz));
        } catch (final JsonSyntaxException e) {
            return new Result<>(HttpError.BAD_JSON_SYNTAX);
        }
    }
}
