package jchess;

import org.jboss.logging.Logger;

public final class Logging {
    private Logging() {
        // nothing to do
    }

    private static final Logger LOGGER = Logger.getLogger("Message");

    public static void logIncoming(final String message) {
        LOGGER.infof("IN: %s", message);
    }

    public static void logOutgoing(final String message) {
        LOGGER.infof("OUT: %s", message);
    }
}
