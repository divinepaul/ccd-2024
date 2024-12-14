package jchess.communication.in;

/**
 * Deserialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "userName": "string"
 * }
 *}
 */
public class UserCreationAction implements JsonDeserializable {
    private String userName;

    public String getUserName() {
        return this.userName;
    }
}
