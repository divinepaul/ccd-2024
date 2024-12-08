package jchess.communication.out;

import jchess.core.CoreUser;

/**
 * Serialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "id": "number",
 *     "userName": "string",
 *     "auth": "string"
 * }
 *}
 */
public class CommAuthUser extends CommUser {
    private final String auth;

    public CommAuthUser(final CoreUser user) {
        super(user);
        this.auth = user.getAuth();
    }

    public String getAuth() {
        return auth;
    }
}
