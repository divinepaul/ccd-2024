package jchess.communication.in;

/**
 * Deserialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "userId": "number",
 *     "auth": "string",
 *     "lobbyName": "string"
 * }
 *}
 */
public class LobbyCreationAction extends AuthAction {
    private String lobbyName;

    public String getLobbyName() {
        return this.lobbyName;
    }
}
