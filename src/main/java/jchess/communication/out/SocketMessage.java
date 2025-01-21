package jchess.communication.out;

/**
 * Serialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "type": "number",
 *     "payload": "any"
 * }
 *}
 * <p>
 * This is merely a wrapper object for other {@link JsonSerializable} objects.
 * All objects sent over a websocket connection are wrapped in this type to help clients
 * with deserialization. The type field provides a hint to the type of object that is contained in payload.
 */
public class SocketMessage implements JsonSerializable {
    private final SocketMessageType type;
    private final JsonSerializable payload;

    public SocketMessage(final CommLobby lobby) {
        this.type = SocketMessageType.LOBBY_UPDATE;
        this.payload = lobby;
    }

    public SocketMessage(final CommGame game, final SocketMessageType type) {
        this.type = type;
        this.payload = game;
    }

    public SocketMessageType getType() {
        return this.type;
    }

    public JsonSerializable getPayload() {
        return this.payload;
    }
}
