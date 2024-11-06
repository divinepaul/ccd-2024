package jchess;

import org.hamcrest.MatcherAssert;
import org.hamcrest.collection.IsIterableContainingInAnyOrder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MovementTests {

    private TestInfo info;

    @BeforeEach
    void init(final TestInfo info) {
        this.info = info;
    }

    /**
     * Pawns can move forward by exactly one square, unless they are positioned in the second row,
     * in which case they can also move forward by two squares.
     */
    @ParameterizedTest
    @CsvSource(delimiter = ';', textBlock = """
            b[K7:0,P0:0], w[K3:7]; 0:0->0:1
            b[K7:0,P0:1], w[K3:7]; 0:1->0:2-3
            b[K7:0,P0:2], w[K3:7]; 0:2->0:3
            b[K7:0,P0:3], w[K3:7]; 0:3->0:4
            b[K7:0,P0:4], w[K3:7]; 0:4->0:5
            b[K7:0,P0:5], w[K3:7]; 0:5->0:6
            b[K7:0,P0:6], w[K3:7]; 0:6->0:7
            b[K7:0,P0:7], w[K3:7]; 0:7->XXX
            """)
    void testPawnForward(final String testScenario, final String expectedMoves) {
        test(testScenario, expectedMoves);
    }

    /**
     * Tests that pawns are capable of moving to a diagonal piece in front of them,
     * but only if that piece belongs to an opponent.
     */
    @ParameterizedTest
    @CsvSource(delimiter = ';', textBlock = """
            b[K7:0,P3:3], w[K3:7,P2:4]; 3:3->2:4,3:3->3:4, 2:4->2:3,2:4->3:3
            b[K7:0,P3:3], w[K3:7,P4:4]; 3:3->4:4,3:3->3:4, 4:4->4:3,4:4->3:3
            b[K7:0,P3:3,P4:4,P2:4], w[K3:7]; 3:3->3:4
            b[K7:0], w[K3:7,P3:3,P4:2,P2:2]; 3:3->3:2
            """)
    void testPawnHit(final String testScenario, final String expectedMoves) {
        test(testScenario, expectedMoves);
    }

    /**
     * The rook can move on the horizontal and vertical axis.
     */
    @ParameterizedTest
    @CsvSource(delimiter = ';', textBlock = """
            b[K7:0,R5:5], w[K7:7]; 5:5->5:0-7, 5:5->0-7:5
            """)
    void testRookMove(final String testScenario, final String expectedMoves) {
        test(testScenario, expectedMoves);
    }

    /**
     * The knight can move in an L-Shape, even if the path is occluded by other pieces.
     */
    @ParameterizedTest
    @CsvSource(delimiter = ';', textBlock = """
            b[K7:0,H3:3,P3:4,P4:4,P4:3,P4:2,P3:2,P2:2,P2:3,P2:4], w[K7:7]; 3:3->1:2, 3:3->1:4, 3:3->2:1, 3:3->4:1, 3:3->5:2, 3:3->5:4, 3:3->2:5, 3:3->4:5
            """)
    void testKnightMove(final String testScenario, final String expectedMoves) {
        test(testScenario, expectedMoves);
    }

    /**
     * The bishop can move on diagonal lines.
     */
    @ParameterizedTest
    @CsvSource(delimiter = ';', textBlock = """
            b[K7:0,B3:3], w[K5:7]; 3:3->0-7:0-7, 3:3->6-0:0-6
            """)
    void testBishopMove(final String testScenario, final String expectedMoves) {
        test(testScenario, expectedMoves);
    }

    /**
     * The queen can move on the horizontal and vertical axis,
     * as well as the diagonal lines.
     */
    @ParameterizedTest
    @CsvSource(delimiter = ';', textBlock = """
            b[K7:0,Q3:3], w[K5:7]; 3:3->0-7:0-7, 3:3->6-0:0-6, 3:3->0-7:3, 3:3->3:0-7
            """)
    void testQueenMove(final String testScenario, final String expectedMoves) {
        test(testScenario, expectedMoves);
    }

    /**
     * The king can move one square horizontally, vertically and diagonally.
     * The king cannot move in range of an opposing piece.
     */
    @ParameterizedTest
    @CsvSource(delimiter = ';', textBlock = """
            b[K2:2], w[K7:7]; 2:2->1-3:3, 2:2->1-3:2, 2:2->1-3:1
            b[K2:2], w[K2:4]; 2:2->1-3:2, 2:2->1-3:1
            """)
    void testKingMove(final String testScenario, final String expectedMoves) {
        test(testScenario, expectedMoves);
    }

    /**
     * Pieces cannot move onto allied pieces.
     */
    @ParameterizedTest
    @CsvSource(delimiter = ';', textBlock = """
            b[K0:7,P0:0,P0:1],          w[K7:7]; 0:0->XXX
            b[K0:7,R0:0,P1:0,P0:1],     w[K7:7]; 0:0->XXX
            b[K0:7,H0:0,P1:2,P2:1],     w[K7:7]; 0:0->XXX
            b[K0:7,B0:0,P1:1],          w[K7:7]; 0:0->XXX
            b[K0:7,Q0:0,P0:1,P1:0,P1:1] w[K7:7]; 0:0->XXX
            b[K0:0,P0:1,P1:0,P1:1],     w[K7:7]; 0:0->XXX
            """)
    void testBlockingAllies(final String testScenario, final String expectedMoves) {
        test(testScenario, expectedMoves);
    }

    /**
     * Pieces can move onto the square of an opposing piece.
     */
    @ParameterizedTest
    @CsvSource(delimiter = ';', textBlock = """
            b[K7:0, R0:0], w[K7:7, P0:1, P1:0]; 0:0->1:0, 0:0->0:1
            b[K7:0, H0:0], w[K7:7, P1:2, P2:1]; 0:0->2:1, 0:0->1:2
            b[K7:0, B0:0], w[K7:7, P1:1]; 0:0->1:1
            b[K7:0, Q0:0], w[K7:7, P0:1, P1:0, P1:1]; 0:0->1:0, 0:0->0:1, 0:0->1:1
            b[K7:0, K0:0], w[K7:7, P0:1, P1:1]; 0:0->1:1, 0:0->0:1
            """)
    void testPieceTake(final String testScenario, final String expectedMoves) {
        test(testScenario, expectedMoves);
    }

    /**
     * If the king is checked a piece can only move to un-check the king,
     * through blocking or by taking.
     */
    @ParameterizedTest
    @CsvSource(delimiter = ';', textBlock = """
            b[K0:0, R2:1], w[K7:0, B2:2];   2:1->2:2, 2:1->1:1
            b[K0:0, H3:0], w[K7:0, B2:2];   3:0->2:2, 3:0->1:1
            b[K0:0, B2:0], w[K7:0, B1:1];   2:0->1:1
            b[K0:0, Q2:1], w[K7:0, B2:2];   2:1->2:2, 2:1->1:1
            b[K0:0], w[K7:0, Q1:1];         0:0->1:1
            """)
    void testCheckLimitations(final String testScenario, final String expectedMoves) {
        test(testScenario, expectedMoves);
    }

    private void test(final String testScenario, final String expectedMoves) {
        final TestScenario scenario;
        try {
            scenario = new TestScenario(testScenario, "b", "w");
        } catch (final IllegalArgumentException e) {
            e.printStackTrace();
            Assertions.fail("Failed to parse scenario: " + testScenario);
            return;
        }

        final Game game = scenario.getGame();
        final ExpectedMoves expected = new ExpectedMoves(game, expectedMoves);

        System.out.println("Test " + this.info.getDisplayName() + "...");
        testMoves(game, expected);
        System.out.println("Test complete");
    }

    private static void testMoves(final Game game, final ExpectedMoves expected) {
        System.out.println(stringDisplay(game, expected));

        for (final Map.Entry<Square, List<Square>> entry : expected.getExpectedMoves().entrySet()) {
            testPosition(game, entry.getKey(), entry.getValue());
        }
    }

    private static void testPosition(final Game game, final Square from, final List<Square> expected) {
        if (from.piece == null) {
            Assertions.fail("Expected piece at " + from.pozX + ":" + from.pozY + ", but found none. Game:\n" + game);
        }

        final List<Square> actual = from.piece.allMoves();

        if (expected.isEmpty()) {
            Assertions.assertTrue(actual.isEmpty(), "Expected no possible moves, but found " + actual.stream().map(Square::toString).collect(Collectors.joining(", ", "[", "]")));
        }

        MatcherAssert.assertThat(
                "The actual moves do not match the expected moves. Game:\n" + game,
                actual,
                IsIterableContainingInAnyOrder.containsInAnyOrder(expected.toArray(new Square[0])));
    }

    private static String stringDisplay(final Game game, final ExpectedMoves moves) {
        final Chessboard chessboard = game.chessboard;
        final StringBuilder builder = new StringBuilder("   ");

        for (final Square square : chessboard.squares[0]) {
            builder.append(" ").append(square.pozY).append("  ");
        }

        builder.append("\n");

        final List<Square> expected = moves.getExpectedMoves()
                .values()
                .stream()
                .flatMap(List::stream)
                .toList();

        for (int r = 0; r < chessboard.squares.length; r++) {
            final StringBuilder row = new StringBuilder(r).append(" ");
            row.append(r).append(" ");

            for (int c = 0; c < chessboard.squares[r].length; c++) {
                final Square square = chessboard.squares[r][c];
                if (expected.contains(square)) {
                    row.append("\u001B[32m");
                }
                row.append("[");
                final String s = (square.piece == null) ? "  " : square.piece.player.name + square.piece.name.charAt(0);
                row.append(s).append("]");
                row.append("\u001B[0m");
            }
            builder.append(row).append("\n");
        }
        return builder.toString();
    }
}
