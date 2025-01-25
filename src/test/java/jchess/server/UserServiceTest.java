package jchess.server;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.Predicate;

public class UserServiceTest extends ApiTest {
    static final String USER_CREATE = "3chess/api/user/create";
    static final String USER_GET = "3chess/api/user/%s";

    /**
     * Requests to {@code 3chess/api/user/create} should succeed and return the new user with authentication information,
     * if the provided username is unique.
     */
    @Test
    void testUniqueUserCreation() {
        final String username = "uniqueUserTest_" + uniqueSuffix;
        final RequestConfig request = ApiUtil.newUserCreateRequest(username);

        final List<Predicate<TestAuthUser>> predicates = List.of(user -> user.getUserName().equals(username));
        final ExpectedResponse<TestAuthUser> response = new ExpectedResponse<>(200, TestAuthUser.class, predicates);

        super.testRequest(request, response);
    }

    /**
     * Requests to {@code 3chess/api/user/create} should fail if the provided username is not unique.
     */
    @Test
    void testDuplicateUserCreation() {
        final String username = "duplicateUserTest_" + uniqueSuffix;
        final RequestConfig request = ApiUtil.newUserCreateRequest(username);

        final List<Predicate<TestAuthUser>> predicates = List.of(user -> user.getUserName().equals(username));
        final ExpectedResponse<TestAuthUser> firstResponse = new ExpectedResponse<>(200, TestAuthUser.class, predicates);
        final ExpectedResponse<TestAuthUser> secondResponse = new ExpectedResponse<>(400, TestAuthUser.class, List.of());

        super.testRequest(request, firstResponse);
        super.testRequest(request, secondResponse);
    }

    /**
     * Requests to {@code 3chess/api/user/{id}} should succeed and return the user with matching id if the user exists.
     */
    @Test
    void testUserExists() {
        final String username = "userExistsTest_" + uniqueSuffix;

        final RequestConfig createRequest = ApiUtil.newUserCreateRequest(username);
        final TestAuthUser user = testRequest(createRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));

        final RequestConfig getRequest = ApiUtil.newUserGetRequest(user.getId());
        final List<Predicate<TestUser>> predicates = List.of(u -> u.getId().equals(user.getId()), u -> u.getUserName().equals(username));
        testRequest(getRequest, new ExpectedResponse<>(200, TestUser.class, predicates));
    }

    /**
     * Requests to {@code 3chess/api/user/{id}} should fail if no user with matching id exists.
     */
    @Test
    void testUserNotFound() {
        testRequest(ApiUtil.newUserGetRequest("invalidId"), new ExpectedResponse<>(404, TestUser.class, List.of()));
    }
}
