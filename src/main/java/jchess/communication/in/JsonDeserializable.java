package jchess.communication.in;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import jchess.server.HttpError;
import jchess.server.Result;

import java.util.Arrays;

public interface JsonDeserializable {
    static <T extends JsonDeserializable> Result<T> deserialize(final String json, final Class<T> clazz) {
        final Gson gson = new Gson();
        try {
            final T object = gson.fromJson(json, clazz);
            if (hasNullFields(object)) {
                return new Result<>(HttpError.BAD_JSON_SYNTAX);
            }
            return new Result<>(gson.fromJson(json, clazz));
        } catch (final JsonSyntaxException e) {
            return new Result<>(HttpError.BAD_JSON_SYNTAX);
        }
    }

    private static <T> boolean hasNullFields(final T object) {
        return Arrays.stream(object.getClass().getDeclaredFields())
                .peek(field -> field.setAccessible(true))
                .anyMatch(field -> {
                    try {
                        return field.get(object) == null;
                    } catch (final IllegalAccessException e) {
                        e.printStackTrace();
                        return true;
                    }
                });
    }
}
