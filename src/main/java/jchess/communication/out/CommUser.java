package jchess.communication.out;

import jchess.core.CoreUser;

/**
 * Serialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "id": "number",
 *     "userName": "string"
 * }
 *}
 */
public class CommUser extends CommObject {
    private final String userName;

    public CommUser(final CoreUser user) {
        super(user);
        this.userName = user.getUsername();
    }

    public String getUserName() {
        return userName;
    }
}
