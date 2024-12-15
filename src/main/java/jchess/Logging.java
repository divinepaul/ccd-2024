package jchess;

import org.jboss.logging.Logger;

public class Logging {
    private static final Logger LOGGER = Logger.getLogger("Message");

    public static void logIncoming(final String message) {
        LOGGER.infof("IN: %s", message);
    }

    public static void logOutgoing(final String message) {
        LOGGER.infof("OUT: %s", message);
    }
}
