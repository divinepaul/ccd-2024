package jchess.core;

public class CoreUser extends CoreObject {
    private final String username;
    private final String auth;

    public CoreUser(final String username) {
        super();
        this.username = username;
        this.auth = AuthGenerator.generate();
    }

    public String getUsername() {
        return this.username;
    }

    public String getAuth() {
        return this.auth;
    }
}
