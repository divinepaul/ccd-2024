package jchess.server;

import jchess.communication.out.CommGameStart;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.Future;
import java.util.function.Predicate;

public class LobbyServiceTest extends ApiTest {
    static final String LOBBY_CREATE = "3chess/api/lobby/create";
    static final String LOBBY_JOIN = "3chess/api/lobby/join";
    static final String LOBBY_START = "3chess/api/lobby/start";
    static final String LOBBY_SOCKET = "3chess/socket/lobby/%s";

    /**
     * Requests to {@code 3chess/api/lobby/create} from an authenticated user should succeed and return the new lobby,
     * if the provided lobby name is unique. The authenticated user is the owner of the lobby.
     */
    @Test
    void testUniqueLobbyCreation() {
        final RequestConfig ownerCreateRequest = ApiUtil.newUserCreateRequest("uniqueLobbyTest_owner_" + this.uniqueSuffix);
        final TestAuthUser owner = testRequest(ownerCreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));

        final String lobbyName = "uniqueLobbyTest_" + this.uniqueSuffix;
        final RequestConfig lobbyCreateRequest = ApiUtil.newLobbyCreateRequest(owner, lobbyName);
        final List<Predicate<TestLobby>> predicates = List.of(
                lobby -> lobby.getLobbyName().equals(lobbyName),
                lobby -> lobby.getOwnerId().equals(owner.getId())
        );

        testRequest(lobbyCreateRequest, new ExpectedResponse<>(200, TestLobby.class, predicates));
    }

    /**
     * Requests to {@code 3chess/api/lobby/create} from an authenticated user should fail if the provided lobby name is
     * not unique.
     */
    @Test
    void testDuplicateLobbyCreation() {
        final RequestConfig ownerCreateRequest = ApiUtil.newUserCreateRequest("duplicateLobbyTest_owner_" + this.uniqueSuffix);
        final TestAuthUser owner = testRequest(ownerCreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));

        final String lobbyName = "duplicateLobbyTest_" + this.uniqueSuffix;
        final RequestConfig lobbyCreateRequest = ApiUtil.newLobbyCreateRequest(owner, lobbyName);
        testRequest(lobbyCreateRequest, new ExpectedResponse<>(200, TestLobby.class, List.of()));
        testRequest(lobbyCreateRequest, new ExpectedResponse<>(400, TestLobby.class, List.of()));
    }

    /**
     * Requests to {@code 3chess/api/lobby/join} from an authorized user should succeed if a lobby with the provided
     * name exists and the lobby is not full. On success, the updated lobby object is returned containing the joined
     * user.
     */
    @Test
    void testSuccessfulLobbyJoin() {
        final String namePrefix = "successLobbyJoinTest_";
        final RequestConfig ownerCreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "owner_" + this.uniqueSuffix);
        final RequestConfig memberCreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "member_" + this.uniqueSuffix);

        final TestAuthUser owner = testRequest(ownerCreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));
        final TestAuthUser member = testRequest(memberCreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));

        final RequestConfig lobbyCreateRequest = ApiUtil.newLobbyCreateRequest(owner, namePrefix + uniqueSuffix);
        testRequest(lobbyCreateRequest, new ExpectedResponse<>(200, TestLobby.class, List.of()));

        final RequestConfig lobbyJoinRequest = ApiUtil.newLobbyJoinRequest(member, namePrefix + uniqueSuffix);
        final List<Predicate<TestLobby>> predicates = List.of(lobby -> lobby.getUserIds().contains(member.getId()));
        testRequest(lobbyJoinRequest, new ExpectedResponse<>(200, TestLobby.class, predicates));
    }

    /**
     * Requests to {@code 3chess/api/lobby/join} from an authorized user should fail if no lobby with the provided lobby
     * name exists.
     */
    @Test
    void testLobbyNotFound() {
        final RequestConfig memberCreateRequest = ApiUtil.newUserCreateRequest("lobbyNotFound_member_" + this.uniqueSuffix);
        final TestAuthUser member = testRequest(memberCreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));

        final RequestConfig lobbyJoinRequest = ApiUtil.newLobbyJoinRequest(member, "lobbyNotFound_" + uniqueSuffix);
        testRequest(lobbyJoinRequest, new ExpectedResponse<>(404, TestLobby.class, List.of()));
    }

    /**
     * Requests to {@code 3chess/api/lobby/join} from an authorized user should fail if the lobby is already full.
     */
    @Test
    void testFullLobbyJoin() {
        final String namePrefix = "fullLobbyJoinTest_";
        final RequestConfig ownerCreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "owner_" + this.uniqueSuffix);
        final RequestConfig member1CreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "member1_" + this.uniqueSuffix);
        final RequestConfig member2CreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "member2_" + this.uniqueSuffix);
        final RequestConfig member3CreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "member3_" + this.uniqueSuffix);

        final TestAuthUser owner = testRequest(ownerCreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));
        final TestAuthUser member1 = testRequest(member1CreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));
        final TestAuthUser member2 = testRequest(member2CreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));
        final TestAuthUser member3 = testRequest(member3CreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));

        final String lobbyName = namePrefix + this.uniqueSuffix;
        final RequestConfig lobbyCreateRequest = ApiUtil.newLobbyCreateRequest(owner, lobbyName);
        final RequestConfig lobbyJoinRequest1 = ApiUtil.newLobbyJoinRequest(member1, lobbyName);
        final RequestConfig lobbyJoinRequest2 = ApiUtil.newLobbyJoinRequest(member2, lobbyName);
        final RequestConfig lobbyJoinRequest3 = ApiUtil.newLobbyJoinRequest(member3, lobbyName);

        testRequest(lobbyCreateRequest, new ExpectedResponse<>(200, TestLobby.class, List.of()));
        testRequest(lobbyJoinRequest1, new ExpectedResponse<>(200, TestLobby.class, List.of()));
        testRequest(lobbyJoinRequest2, new ExpectedResponse<>(200, TestLobby.class, List.of()));

        testRequest(lobbyJoinRequest3, new ExpectedResponse<>(400, TestLobby.class, List.of()));
    }

    /**
     * Requests to {@code 3chess/api/lobby/start} from an authorized user should succeed and return the new game if the
     * user is the lobby owner.
     */
    @Test
    void testLobbyStart() {
        final String namePrefix = "lobbyStartTest_";
        final RequestConfig ownerCreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "owner_" + this.uniqueSuffix);
        final RequestConfig member1CreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "member1_" + this.uniqueSuffix);
        final RequestConfig member2CreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "member2_" + this.uniqueSuffix);

        final TestAuthUser owner = testRequest(ownerCreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));
        final TestAuthUser member1 = testRequest(member1CreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));
        final TestAuthUser member2 = testRequest(member2CreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));

        final String lobbyName = namePrefix + this.uniqueSuffix;
        final RequestConfig lobbyCreateRequest = ApiUtil.newLobbyCreateRequest(owner, lobbyName);
        final RequestConfig lobbyJoinRequest1 = ApiUtil.newLobbyJoinRequest(member1, lobbyName);
        final RequestConfig lobbyJoinRequest2 = ApiUtil.newLobbyJoinRequest(member2, lobbyName);

        final TestLobby lobby = testRequest(lobbyCreateRequest, new ExpectedResponse<>(200, TestLobby.class, List.of()));
        testRequest(lobbyJoinRequest1, new ExpectedResponse<>(200, TestLobby.class, List.of()));
        testRequest(lobbyJoinRequest2, new ExpectedResponse<>(200, TestLobby.class, List.of()));

        final RequestConfig lobbyStartRequest = ApiUtil.newLobbyStartRequest(owner, lobby.getId());
        testRequest(lobbyStartRequest, new ExpectedResponse<>(200, TestLobbyStart.class, List.of()));
    }

    /**
     * Requests to {@code 3chess/api/lobby/start} from an authorized user should fail if the user is not the lobby owner.
     */
    @Test
    void testLobbyStartUnauthorized() {
        final String namePrefix = "lobbyStartUnauthorizedTest_";
        final RequestConfig ownerCreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "owner_" + this.uniqueSuffix);
        final RequestConfig member1CreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "member1_" + this.uniqueSuffix);
        final RequestConfig member2CreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "member2_" + this.uniqueSuffix);

        final TestAuthUser owner = testRequest(ownerCreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));
        final TestAuthUser member1 = testRequest(member1CreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));
        final TestAuthUser member2 = testRequest(member2CreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));

        final String lobbyName = namePrefix + this.uniqueSuffix;
        final RequestConfig lobbyCreateRequest = ApiUtil.newLobbyCreateRequest(owner, lobbyName);
        final RequestConfig lobbyJoinRequest1 = ApiUtil.newLobbyJoinRequest(member1, lobbyName);
        final RequestConfig lobbyJoinRequest2 = ApiUtil.newLobbyJoinRequest(member2, lobbyName);

        final TestLobby lobby = testRequest(lobbyCreateRequest, new ExpectedResponse<>(200, TestLobby.class, List.of()));
        testRequest(lobbyJoinRequest1, new ExpectedResponse<>(200, TestLobby.class, List.of()));
        testRequest(lobbyJoinRequest2, new ExpectedResponse<>(200, TestLobby.class, List.of()));

        final RequestConfig lobbyStartRequest = ApiUtil.newLobbyStartRequest(member1, lobby.getId());
        testRequest(lobbyStartRequest, new ExpectedResponse<>(401, TestLobbyStart.class, List.of()));
    }

    /**
     * For each existing lobby, a websocket under {@code 3chess/socket/lobby/{id}} should be available.
     */
    @Test
    void testLobbySocketConnection() {
        final String namePrefix = "lobbySocketConnectionTest_";

        final RequestConfig ownerCreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "owner_" + this.uniqueSuffix);
        final TestAuthUser owner = testRequest(ownerCreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));

        final RequestConfig lobbyCreateRequest = ApiUtil.newLobbyCreateRequest(owner, namePrefix + uniqueSuffix);
        final TestLobby lobby = testRequest(lobbyCreateRequest, new ExpectedResponse<>(200, TestLobby.class, List.of()));

        final TestSocket lobbySocket = this.openTestSocket(String.format(LOBBY_SOCKET, lobby.getId()));
        lobbySocket.onTestEnd();
    }

    /**
     * When a user joins the lobby,
     * the websocket under {@code 3chess/socket/lobby/{id}} should send the updated lobby state to all registered clients.
     */
    @Test
    void testLobbySocketUpdateMessage() {
        final String namePrefix = "lobbyJoinSocketTest_";
        final RequestConfig ownerCreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "owner_" + this.uniqueSuffix);
        final RequestConfig memberCreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "member_" + this.uniqueSuffix);

        final TestAuthUser owner = testRequest(ownerCreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));
        final TestAuthUser member = testRequest(memberCreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));

        final RequestConfig lobbyCreateRequest = ApiUtil.newLobbyCreateRequest(owner, namePrefix + uniqueSuffix);
        final RequestConfig lobbyJoinRequest = ApiUtil.newLobbyJoinRequest(member, namePrefix + uniqueSuffix);
        final TestLobby lobby = testRequest(lobbyCreateRequest, new ExpectedResponse<>(200, TestLobby.class, List.of()));

        final TestSocket lobbySocket = this.openTestSocket(String.format(LOBBY_SOCKET, lobby.getId()));
        final Future<String> joinMessage = lobbySocket.getNextMessage();
        testRequest(lobbyJoinRequest, new ExpectedResponse<>(200, TestLobby.class, List.of()));

        final List<Predicate<TestSocketLobbyUpdate>> predicates = List.of(message ->
                message.getPayload().getUserIds().contains(member.getId()));
        lobbySocket.validateMessageBlocking(joinMessage, TestSocketLobbyUpdate.class, predicates);

        lobbySocket.onTestEnd();
    }

    /**
     * When the lobby owner starts the game,
     * the websocket under {@code 3chess/socket/lobby/{id}} should the game start message to all registered clients.
     */
    @Test
    void testLobbySocketStartMessage() {
        final String namePrefix = "lobbyStartSocketTest_";
        final RequestConfig ownerCreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "owner_" + this.uniqueSuffix);
        final RequestConfig member1CreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "member1_" + this.uniqueSuffix);
        final RequestConfig member2CreateRequest = ApiUtil.newUserCreateRequest(namePrefix + "member2_" + this.uniqueSuffix);

        final TestAuthUser owner = testRequest(ownerCreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));
        final TestAuthUser member1 = testRequest(member1CreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));
        final TestAuthUser member2 = testRequest(member2CreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));

        final String lobbyName = namePrefix + this.uniqueSuffix;
        final RequestConfig lobbyCreateRequest = ApiUtil.newLobbyCreateRequest(owner, lobbyName);
        final RequestConfig lobbyJoinRequest1 = ApiUtil.newLobbyJoinRequest(member1, lobbyName);
        final RequestConfig lobbyJoinRequest2 = ApiUtil.newLobbyJoinRequest(member2, lobbyName);

        final TestLobby lobby = testRequest(lobbyCreateRequest, new ExpectedResponse<>(200, TestLobby.class, List.of()));
        testRequest(lobbyJoinRequest1, new ExpectedResponse<>(200, TestLobby.class, List.of()));
        testRequest(lobbyJoinRequest2, new ExpectedResponse<>(200, TestLobby.class, List.of()));

        final RequestConfig lobbyStartRequest = ApiUtil.newLobbyStartRequest(owner, lobby.getId());
        final TestSocket lobbySocket = this.openTestSocket(String.format(LOBBY_SOCKET, lobby.getId()));
        final Future<String> gameStartMessage = lobbySocket.getNextMessage();

        testRequest(lobbyStartRequest, new ExpectedResponse<>(200, CommGameStart.class, List.of()));
        lobbySocket.validateMessageBlocking(gameStartMessage, TestSocketLobbyStart.class, List.of());

        lobbySocket.onTestEnd();
    }
}