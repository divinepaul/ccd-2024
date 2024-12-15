package jchess.server;

import jakarta.ws.rs.core.Response;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public class Result<T> {
    private final T value;
    private final HttpError error;

    public Result(final T value) {
        this(value, null);
    }

    public Result(final HttpError error) {
        this(null, error);
    }

    private Result(final T value, final HttpError error) {
        this.value = value;
        this.error = error;
    }

    public static <T> Result<T> fromOptional(final Optional<T> optional, final HttpError onEmptyError) {
        return optional.map(Result::new).orElse(new Result<>(onEmptyError));
    }

    public <U> Result<U> flatMap(final Function<T, Result<U>> onSuccessMapping) {
        if (this.error != null) {
            return new Result<>(this.error);
        }
        return onSuccessMapping.apply(this.value);
    }

    public <U> Result<U> map(final Function<T, U> onSuccessMapping) {
        if (this.error != null) {
            return new Result<>(this.error);
        }
        return new Result<>(onSuccessMapping.apply(this.value));
    }

    public Result<T> test(final Predicate<T> predicate, final HttpError onFalseError) {
        if (this.error != null) {
            return new Result<>(this.error);
        }
        if (!predicate.test(this.value)) {
            return new Result<>(onFalseError);
        }

        return new Result<>(this.value);
    }

    public Response toResponse(final Function<T, Response> onSuccessMapping) {
        if (this.error != null) {
            return this.error.newResponse();
        }

        return onSuccessMapping.apply(this.value);
    }

    public boolean isOk() {
        return this.error == null;
    }

    public T getValue() {
        return this.value;
    }

    public HttpError getError() {
        return this.error;
    }
}
