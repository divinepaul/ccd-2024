package jchess.server;

import java.util.List;
import java.util.function.Predicate;

public record ExpectedResponse<T>(int statusCode, Class<T> bodyClass, List<Predicate<T>> predicates) {
}
