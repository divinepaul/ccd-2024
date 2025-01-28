package jchess.server;

import java.util.List;
import java.util.function.Predicate;

public class ExpectedSocketMessage<T> {
    private final Class<T> messageContentClass;
    private final List<Predicate<T>> onMessagePredicates;

    ExpectedSocketMessage(final Class<T> messageContentClass, final List<Predicate<T>> onMessagePredicates) {
        this.messageContentClass = messageContentClass;
        this.onMessagePredicates = onMessagePredicates;
    }

    public Class<T> getMessageContentClass() {
        return this.messageContentClass;
    }

    public List<Predicate<T>> getOnMessagePredicates() {
        return this.onMessagePredicates;
    }
}
