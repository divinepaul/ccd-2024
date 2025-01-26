package jchess.server;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;
import java.util.concurrent.Future;
import java.util.function.Predicate;

public class GameServiceTest extends ApiTest {
    private static final String GAME_SOCKET = "3chess/socket/game/%s";

    @Test
    void testGameSocketConnection() throws InterruptedException {
        final TestState state = this.prepareGameStartState("gameSocketConnectionTest_");

        final List<Predicate<TestSocketGameSnapshot>> predicates = List.of(
                game -> game.getPayload().getId().equals(state.gameId()),
                game -> {
                    final TestGameSnapshot snapshot = game.getPayload();
                    return snapshot.getActiveUserId().equals(state.owner().getId());
                },
                game -> {
                    final TestGameSnapshot snapshot = game.getPayload();
                    return snapshot.getOccupiedCells().stream()
                            .filter(cell -> cell.getPiece().getPiece().equals("KING"))
                            .count() == 3;
                }
        );

        final TestSocket gameSocket = this.openTestSocket(String.format(GAME_SOCKET, state.gameId()));
        final Future<String> message = gameSocket.getNextMessage();

        gameSocket.validateMessageBlocking(message, TestSocketGameSnapshot.class, predicates);

        gameSocket.onTestEnd();
    }

    private TestState prepareGameStartState(final String prefix) {
        final RequestConfig ownerCreateRequest = ApiUtil.newUserCreateRequest(prefix + "owner_" + this.uniqueSuffix);
        final RequestConfig member1CreateRequest = ApiUtil.newUserCreateRequest(prefix + "member1_" + this.uniqueSuffix);
        final RequestConfig member2CreateRequest = ApiUtil.newUserCreateRequest(prefix + "member2_" + this.uniqueSuffix);

        final TestAuthUser owner = testRequest(ownerCreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));
        final TestAuthUser member1 = testRequest(member1CreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));
        final TestAuthUser member2 = testRequest(member2CreateRequest, new ExpectedResponse<>(200, TestAuthUser.class, List.of()));

        final String lobbyName = prefix + "lobby_" + this.uniqueSuffix;
        final RequestConfig lobbyCreateRequest = ApiUtil.newLobbyCreateRequest(owner, lobbyName);
        final RequestConfig lobbyJoinRequest1 = ApiUtil.newLobbyJoinRequest(member1, lobbyName);
        final RequestConfig lobbyJoinRequest2 = ApiUtil.newLobbyJoinRequest(member2, lobbyName);

        final TestLobby lobby = testRequest(lobbyCreateRequest, new ExpectedResponse<>(200, TestLobby.class, List.of()));
        testRequest(lobbyJoinRequest1, new ExpectedResponse<>(200, TestLobby.class, List.of()));
        testRequest(lobbyJoinRequest2, new ExpectedResponse<>(200, TestLobby.class, List.of()));

        final RequestConfig lobbyStartRequest = ApiUtil.newLobbyStartRequest(owner, lobby.getId());
        final TestLobbyStart lobbyStart = testRequest(lobbyStartRequest, new ExpectedResponse<>(200, TestLobbyStart.class, List.of()));

        return new TestState(lobbyStart.getGameId(), owner, member1, member2);
    }

    record TestState(BigInteger gameId, TestAuthUser owner, TestAuthUser member1, TestAuthUser member2) {
    }
}
