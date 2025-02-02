package jchess;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

public class KnightMoveTest extends PieceMoveTest {
    @ParameterizedTest
    @EnumSource(Color.class)
    void testMove(final Color color) {
        final Player player = this.players.get(color);
        while (!this.game.getActivePlayer().equals(player)) {
            this.game.switchActivePlayer();
        }

        final HexCell origin = board.getHexCell(8, 8, 8);
        origin.setPiece(new Knight(player));

        final List<PieceMoveTest.P> expect = List.of(
                new PieceMoveTest.P(6, 11, 7), new PieceMoveTest.P(7, 11, 6),
                new PieceMoveTest.P(9, 10, 5), new PieceMoveTest.P(10, 9, 5),
                new PieceMoveTest.P(11, 7, 6), new PieceMoveTest.P(11, 6, 7),
                new PieceMoveTest.P(10, 5, 9), new PieceMoveTest.P(9, 5, 10),
                new PieceMoveTest.P(7, 6, 11), new PieceMoveTest.P(6, 7, 11),
                new PieceMoveTest.P(5, 9, 10), new PieceMoveTest.P(5, 10, 9));
        final List<PieceMoveTest.P> dontExpect = List.of(
                new PieceMoveTest.P(8, 8, 8)
        );

        test(origin, expect, dontExpect);
    }

    @ParameterizedTest
    @EnumSource(Color.class)
    void testCapture(final Color color) {
        final Player player = this.players.get(color);
        while (!this.game.getActivePlayer().equals(player)) {
            this.game.switchActivePlayer();
        }

        final HexCell origin = board.getHexCell(8, 8, 8);
        final HexCell target = board.getHexCell(9, 5, 10);
        origin.setPiece(new Knight(player));
        target.setPiece(new Pawn((color == Color.WHITE) ? game.getPlayerBlack() : game.getPlayerWhite()));

        final List<P> expect = List.of(new P(9, 5, 10));
        final List<P> dontExpect = List.of();

        test(origin, expect, dontExpect);
    }

    @ParameterizedTest
    @EnumSource(Color.class)
    void testBlocked(final Color color) {
        final Player player = this.players.get(color);
        while (!this.game.getActivePlayer().equals(player)) {
            this.game.switchActivePlayer();
        }

        final HexCell origin = board.getHexCell(8, 8, 8);
        final HexCell blocker1 = board.getHexCell(9, 9, 6);
        final HexCell blocker2 = board.getHexCell(9, 10, 5);
        origin.setPiece(new Knight(player));
        blocker1.setPiece(new Pawn(player));
        blocker2.setPiece(new Pawn(player));

        final List<P> expect = List.of(new P(10, 9, 5));
        final List<P> dontExpect = List.of(new P(9, 10, 5));

        test(origin, expect, dontExpect);
    }
}
