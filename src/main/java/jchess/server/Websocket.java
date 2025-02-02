package jchess.server;

import jakarta.websocket.CloseReason;
import jakarta.websocket.Session;

import java.io.IOException;

abstract class Websocket {
    protected void close(final Session session, final CloseReason reason) {
        try {
            session.close(reason);
        } catch (final IOException e) {
            e.printStackTrace();
        }
    }
}
