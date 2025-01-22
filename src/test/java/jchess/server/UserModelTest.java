package jchess.server;

import jchess.core.CoreModel;
import jchess.core.CoreUser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

public class UserModelTest {
    private static final AtomicInteger COUNTER = new AtomicInteger();

    @Test
    public void addUser() {
        final boolean added = CoreModel.getModel().addUser(new CoreUser(getUniqueString()));

        Assertions.assertTrue(added, "Model should add unique user but didn't");
    }

    @Test
    public void rejectAddingExistingUsers() {
        final CoreUser user = new CoreUser(getUniqueString());
        CoreModel.getModel().addUser(user);
        final boolean added = CoreModel.getModel().addUser(user);

        Assertions.assertFalse(added, "Model should reject users with same name but didn't.");
    }

    @Test
    public void findExistingUserByName() {
        final String name = getUniqueString();
        CoreModel.getModel().addUser(new CoreUser(name));
        final Optional<CoreUser> user = CoreModel.getModel().findUser(name);

        Assertions.assertTrue(user.isPresent(), "Model should have found existing user but didn't.");
    }

    @Test
    public void findNonexistentUserByName() {
        final String name = getUniqueString();
        final Optional<CoreUser> user = CoreModel.getModel().findUser(name);

        Assertions.assertTrue(user.isEmpty(), "Model shouldn't have found anything but did.");
    }

    @Test
    public void getUserById() {
        final String name = getUniqueString();
        CoreModel.getModel().addUser(new CoreUser(name));
        CoreModel.getModel().findUser(name).ifPresentOrElse(user -> {
            final BigInteger id = user.getId();
            final Optional<CoreUser> u = CoreModel.getModel().getUser(id);
            if (u.isEmpty()) {
                Assertions.fail("User with id " + id + " not found.");
                return;
            }
            Assertions.assertEquals(id, u.get().getId(), "Model did not return the correct user.");
        }, () -> Assertions.fail("Failure during set up."));
    }

    private static String getUniqueString() {
        return String.valueOf(COUNTER.incrementAndGet());
    }
}
