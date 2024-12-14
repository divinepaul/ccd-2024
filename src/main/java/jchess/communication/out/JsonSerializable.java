package jchess.communication.out;

import com.google.gson.Gson;

public interface JsonSerializable {
    default String jsonEncode() {
        return new Gson().toJson(this);
    }
}
