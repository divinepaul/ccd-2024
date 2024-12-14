package jchess.server;


import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jchess.communication.in.AuthAction;
import jchess.communication.out.JsonSerializable;
import jchess.core.CoreModel;

import java.math.BigInteger;

/**
 * This class defines the root of the API and is required for the EE framework to register the REST services.
 */
@ApplicationPath("/api")
public class RootService extends Application {

    public static <T extends AuthAction> Result<T> authenticate(final T action) {
        final boolean authenticated = CoreModel.getModel()
                .getUser(action.getUserId())
                .map(user -> user.getAuth().equals(action.getAuth()))
                .orElse(false);

        if (authenticated) {
            return new Result<>(action);
        }

        return new Result<>(HttpError.AUTHENTICATION_FAILED);
    }

    public static Response ok(final JsonSerializable serializable) {
        return Response.ok(serializable.jsonEncode())
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    public static Result<BigInteger> parseId(final String id, final HttpError error) {
        try {
            return new Result<>(new BigInteger(id));
        } catch (final NumberFormatException e) {
            return new Result<>(error);
        }
    }
}