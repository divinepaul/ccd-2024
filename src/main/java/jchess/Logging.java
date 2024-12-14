package jchess;

import jchess.communication.out.JsonSerializable;
import org.jboss.logging.Logger;

public class Logging {
    private static final Logger LOGGER = Logger.getLogger("Message");

    public static void logIncoming(final String message) {
        LOGGER.infof("IN: %s", message);
    }

    public static void logOutgoing(final JsonSerializable json) {
        LOGGER.infof("OUT: %s", json.jsonEncode());
    }
}
