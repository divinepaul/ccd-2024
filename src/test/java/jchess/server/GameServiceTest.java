package jchess.server;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.function.Predicate;

public class GameServiceTest extends ApiTest {
    private static final String GAME_SOCKET = "3chess/socket/game/%s";

    static final String MOVE_SEARCH = "3chess/api/game/moves/search";
    static final String MOVE_SELECT = "3chess/api/game/moves/select";

    /**
     * For each existing game, a websocket under {@code 3chess/socket/game/{id}} should be available.
     */
    @Test
    void testGameSocketConnection() {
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

    /**
     * Requests to {@code 3chess/api/game/moves/search} from an authorized user should return possible moves for the piece on the cell.
     */
    @Test
    void testSearchMove() {
        final TestState state = this.prepareGameStartState("searchMoveTest_");

        final TestSocket gameSocket = this.openTestSocket(String.format(GAME_SOCKET, state.gameId()));
        final Future<String> message = gameSocket.getNextMessage();
        final TestGameSnapshot game = gameSocket.validateMessageBlocking(message, TestSocketGameSnapshot.class, List.of()).getPayload();

        game.getOccupiedCells().stream()
                .filter(cell -> cell.getPiece().getPiece().equals("PAWN"))
                .filter(cell -> cell.getPiece().getUserId().equals(state.owner().getId()))
                .findAny()
                .ifPresentOrElse(cell -> {
                    final RequestConfig moveSearchRequest = ApiUtil.newMoveSearchRequest(state.owner(), state.gameId(), cell);
                    final List<Predicate<TestPossibleMoves>> predicates = List.of(
                            moves -> moves.getOrigin().samePosition(cell),
                            moves -> !moves.getTargets().isEmpty()
                    );
                    testRequest(moveSearchRequest, new ExpectedResponse<>(200, TestPossibleMoves.class, predicates));
                }, () -> Assertions.fail("The initial board state should contain pawns but none are present."));
    }

    /**
     * Requests to {@code 3chess/api/game/moves/search} from an authorized user should return an empty list of moves if
     * no piece was on the queried cell.
     */
    @Test
    void testSearchMoveEmptyCell() {
        final TestState state = this.prepareGameStartState("searchMoveEmptyCellTest_");

        final TestSocket gameSocket = this.openTestSocket(String.format(GAME_SOCKET, state.gameId()));
        final Future<String> message = gameSocket.getNextMessage();
        final TestGameSnapshot game = gameSocket.validateMessageBlocking(message, TestSocketGameSnapshot.class, List.of()).getPayload();
        final TestCellPosition center = new TestCellPosition(8, 8, 8);

        final List<Predicate<TestPossibleMoves>> predicates = List.of(
                moves -> moves.getOrigin().samePosition(center),
                moves -> moves.getTargets().isEmpty()
        );

        final RequestConfig moveSearchRequest = ApiUtil.newMoveSearchRequest(state.owner(), game.getId(), center);
        testRequest(moveSearchRequest, new ExpectedResponse<>(200, TestPossibleMoves.class, predicates));
    }

    /**
     * Requests to {@code 3chess/api/game/moves/search} from an authorized user should return an empty list of moves if
     * the queried cell is occupied by an opponent's piece.
     */
    @Test
    void testSearchMoveOtherPlayerCell() {
        final TestState state = this.prepareGameStartState("searchMoveOtherPlayerTest_");

        final TestSocket gameSocket = this.openTestSocket(String.format(GAME_SOCKET, state.gameId()));
        final Future<String> message = gameSocket.getNextMessage();
        final TestGameSnapshot game = gameSocket.validateMessageBlocking(message, TestSocketGameSnapshot.class, List.of()).getPayload();

        game.getOccupiedCells().stream()
                .filter(cell -> cell.getPiece().getPiece().equals("PAWN"))
                .filter(cell -> !cell.getPiece().getUserId().equals(state.owner().getId()))
                .findAny()
                .ifPresentOrElse(cell -> {
                    final RequestConfig moveSearchRequest = ApiUtil.newMoveSearchRequest(state.owner(), state.gameId(), cell);
                    final List<Predicate<TestPossibleMoves>> predicates = List.of(
                            moves -> moves.getOrigin().samePosition(cell),
                            moves -> moves.getTargets().isEmpty()
                    );
                    testRequest(moveSearchRequest, new ExpectedResponse<>(200, TestPossibleMoves.class, predicates));
                }, () -> Assertions.fail("The initial board state should contain pawns but none are present."));
    }

    /**
     * Requests to {@code 3chess/api/game/moves/search} from an authorized user should fail if the user is not the
     * active player.
     */
    @Test
    void testSearchMoveInactiveUser() {
        final TestState state = this.prepareGameStartState("searchMoveEmptyCellTest_");

        final TestSocket gameSocket = this.openTestSocket(String.format(GAME_SOCKET, state.gameId()));
        final Future<String> message = gameSocket.getNextMessage();
        final TestGameSnapshot game = gameSocket.validateMessageBlocking(message, TestSocketGameSnapshot.class, List.of()).getPayload();
        final TestCellPosition center = new TestCellPosition(8, 8, 8);

        final RequestConfig moveSearchRequest = ApiUtil.newMoveSearchRequest(state.member1(), game.getId(), center);
        testRequest(moveSearchRequest, new ExpectedResponse<>(400, TestPossibleMoves.class, List.of()));
    }

    /**
     * Requests to {@code 3chess/api/game/moves/select} from an authorized user should return the new game state if the
     * user is the active player and a valid move is selected.
     * <br>
     * A move (origin, target) is valid exactly when a query to {@code 3chess/api/game/moves/search} with origin returns
     * a list of targets containing target.
     * <br>
     * The updated game state contains the moved piece on the new position,
     * no longer contains the moved piece in its old position and
     * updates the active user to the next player according to round-robin in the order
     * 1. owner, 2. member1, 3. member2
     */
    @Test
    void testMoveSelection() {
        final MoveSelectTestState state = prepareMoveSelectState("moveSelectionTest_");

        state.firstPawnMoves().getTargets().stream()
                .findFirst()
                .ifPresentOrElse(target -> {
                    final RequestConfig moveSelectRequest = ApiUtil.newMoveSelectRequest(
                            state.baseState().owner(),
                            state.baseState().gameId(),
                            state.firstPawnMoves().getOrigin(),
                            target);
                    final List<Predicate<TestGameSnapshot>> predicates = List.of(
                            snapshot -> snapshot.getOccupiedCells().stream()
                                    .filter(c -> c.samePosition(target))
                                    .count() == 1,
                            snapshot -> snapshot.getOccupiedCells().stream()
                                    .filter(c -> c.samePosition(target))
                                    .anyMatch(c -> c.getPiece().getUserId().equals(state.baseState().owner().getId())
                                            && c.getPiece().getPiece().equals("PAWN")),
                            snapshot -> snapshot.getOccupiedCells().stream()
                                    .noneMatch(cell -> state.firstPawnMoves().getOrigin().samePosition(cell)),
                            snapshot -> snapshot.getActiveUserId().equals(state.baseState().member1().getId())
                    );
                    testRequest(moveSelectRequest, new ExpectedResponse<>(200, TestGameSnapshot.class, predicates));
                }, () -> Assertions.fail("At least one move should be possible, but isn't."));
    }

    /**
     * When the active player selects a valid move,
     * the websocket under {@code 3chess/socket/game/{id}} should send the updated game state to all registered clients.
     */
    @Test
    void testGameSocketUpdateMessage() {
        final MoveSelectTestState state = prepareMoveSelectState("lobbySocketUpdateMessageTest_");
        final TestSocket gameSocket = state.gameSocket();
        final Future<String> message = gameSocket.getNextMessage();

        state.firstPawnMoves().getTargets().stream()
                .findFirst()
                .ifPresentOrElse(target -> {
                    final RequestConfig moveSelectRequest = ApiUtil.newMoveSelectRequest(
                            state.baseState().owner(),
                            state.baseState().gameId(),
                            state.firstPawnMoves().getOrigin(),
                            target);
                    final List<Predicate<TestSocketGameSnapshot>> predicates = List.of(
                            snapshot -> snapshot.getPayload().getOccupiedCells().stream()
                                    .filter(c -> c.samePosition(target))
                                    .count() == 1,
                            snapshot -> snapshot.getPayload().getOccupiedCells().stream()
                                    .filter(c -> c.samePosition(target))
                                    .anyMatch(c -> c.getPiece().getUserId().equals(state.baseState().owner().getId())
                                            && c.getPiece().getPiece().equals("PAWN")),
                            snapshot -> snapshot.getPayload().getOccupiedCells().stream()
                                    .noneMatch(cell -> state.firstPawnMoves().getOrigin().samePosition(cell)),
                            snapshot -> snapshot.getPayload().getActiveUserId().equals(state.baseState().member1().getId())
                    );
                    testRequest(moveSelectRequest, new ExpectedResponse<>(200, TestGameSnapshot.class, List.of()));
                    gameSocket.validateMessageBlocking(message, TestSocketGameSnapshot.class, predicates);

                }, () -> Assertions.fail("At least one move should be possible, but isn't."));

        gameSocket.validateMessageBlocking(message, TestSocketGameSnapshot.class, List.of());
        gameSocket.onTestEnd();
    }

    /**
     * Upon ending the game, the websocket under {@code 3chess/socket/game/{id}} should send the game end state to all
     * registered clients. The message includes the updated cell states and the checking and checked player.
     * <p>
     * TODO this has to be rewritten or scrapped when the actual piece placement, piece movement and game logic are done.
     */
    @Test
    @Disabled
    void testGameSocketEndMessage() throws ExecutionException, InterruptedException {
        final MoveSelectTestState state = prepareMoveSelectState("lobbySocketEndMessageTest_");
        final TestSocket gameSocket = state.gameSocket();
        final List<TestCellPosition> targets = List.of(
                new TestCellPosition(8, 8, 8),
                new TestCellPosition(7, 8, 9),
                new TestCellPosition(6, 8, 10)
        );
        final List<TestAuthUser> users = List.of(
                state.baseState().owner(),
                state.baseState().member1,
                state.baseState().member2);

        TestGameSnapshot gameState = state.game;

        for (final TestCellPosition t : targets) {
            for (int i = 0; i < 3; i++) {

                final TestAuthUser user = users.get(i);
                System.out.println(user.getUserName() + "'s turn");

                final TestCell origin = gameState.getOccupiedCells().stream()
                        .filter(c -> c.getPiece().getUserId().equals(user.getId()))
                        .filter(c -> c.getPiece().getPiece().equals("PAWN"))
                        .findFirst()
                        .get();
                final TestCellPosition target = (i == 0) ? t : new TestCellPosition(origin.getA(), origin.getB() - 1, origin.getC() + 1);
                final RequestConfig req = ApiUtil.newMoveSelectRequest(user, gameState.getId(), origin, target);

                final Future<String> message = gameSocket.getNextMessage();
                gameState = testRequest(req, new ExpectedResponse<>(200, TestGameSnapshot.class, List.of()));
                final String msg = message.get();

                try {
                    new Gson().fromJson(msg, TestSocketGameEnd.class);
                    final TestSocketGameEnd gameEnd = gameSocket.validateMessageBlocking(message, TestSocketGameEnd.class, List.of());
                    if (gameEnd.getType().equals("GAME_OVER")) {
                        return;
                    }
                } catch (final JsonSyntaxException e) {
                    // ignore
                }
            }
        }
    }

    /**
     * Requests to {@code 3chess/api/game/moves/select} from an authorized user should fail if the user is not the
     * active player.
     */
    @Test
    void testMoveSelectionInactiveUser() {
        final MoveSelectTestState state = prepareMoveSelectState("moveSelectionInactiveUserTest_");
        final TestCellPosition origin = new TestCellPosition(8, 8, 8);
        final TestCellPosition target = new TestCellPosition(7, 9, 8);

        final RequestConfig moveSelectRequest = ApiUtil.newMoveSelectRequest(
                state.baseState().member1(),
                state.baseState().gameId(),
                origin,
                target
        );

        testRequest(moveSelectRequest, new ExpectedResponse<>(400, TestCellPosition.class, List.of()));
    }

    MoveSelectTestState prepareMoveSelectState(final String prefix) {
        final TestState state = this.prepareGameStartState(prefix);

        final TestSocket gameSocket = this.openTestSocket(String.format(GAME_SOCKET, state.gameId()));
        final Future<String> message = gameSocket.getNextMessage();
        final TestGameSnapshot game = gameSocket.validateMessageBlocking(message, TestSocketGameSnapshot.class, List.of()).getPayload();

        final Optional<MoveSelectTestState> selectState = game.getOccupiedCells().stream()
                .filter(cell -> cell.getPiece().getPiece().equals("PAWN"))
                .filter(cell -> cell.getPiece().getUserId().equals(state.owner().getId()))
                .findAny()
                .map(cell -> {
                    final RequestConfig moveSearchRequest = ApiUtil.newMoveSearchRequest(state.owner(), state.gameId(), cell);
                    final TestPossibleMoves moves = testRequest(moveSearchRequest, new ExpectedResponse<>(200, TestPossibleMoves.class, List.of()));
                    return new MoveSelectTestState(state, game, gameSocket, moves);
                });

        if (selectState.isPresent()) {
            return selectState.get();
        }

        Assertions.fail("The initial board state should contain pawns but none are present.");
        return null;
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

    record MoveSelectTestState(TestState baseState, TestGameSnapshot game, TestSocket gameSocket,
                               TestPossibleMoves firstPawnMoves) {
    }

    record TestState(BigInteger gameId, TestAuthUser owner, TestAuthUser member1, TestAuthUser member2) {
    }
}
