package jchess.communication.out;

import com.google.gson.Gson;
import jchess.core.CoreObject;

import java.math.BigInteger;

public class CommObject implements JsonSerializable {
    private static final Gson GSON = new Gson();
    private final BigInteger id;

    CommObject(final CoreObject object) {
        this.id = object.getId();
    }

    public BigInteger getId() {
        return id;
    }

    @Override
    public String jsonEncode() {
        return GSON.toJson(this);
    }
}
