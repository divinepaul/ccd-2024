package jchess.communication.in;

import java.math.BigInteger;

public abstract class AuthAction implements JsonDeserializable {
    private String auth;
    private BigInteger userId;

    public String getAuth() {
        return this.auth;
    }

    public BigInteger getUserId() {
        return this.userId;
    }
}
