package jchess;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

public class BishopMoveTest extends PieceMoveTest {
    @ParameterizedTest
    @EnumSource(Color.class)
    void testMove(final Color color) {
        final Player player = this.players.get(color);
        while (!this.game.getActivePlayer().equals(player)) {
            this.game.switchActivePlayer();
        }

        final HexCell origin = board.getHexCell(8, 8, 8);
        origin.setPiece(new Bishop(player));

        final List<PieceMoveTest.P> expect = List.of(
                new PieceMoveTest.P(12, 0, 12), new PieceMoveTest.P(4, 16, 4),
                new PieceMoveTest.P(0, 12, 12), new PieceMoveTest.P(16, 4, 4),
                new PieceMoveTest.P(12, 12, 0), new PieceMoveTest.P(4, 4, 16));
        final List<PieceMoveTest.P> dontExpect = List.of(
                new PieceMoveTest.P(8, 8, 8),
                new PieceMoveTest.P(8, 16, 0)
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
        final HexCell target = board.getHexCell(10, 10, 4);
        origin.setPiece(new Bishop(player));
        target.setPiece(new Pawn((color == Color.WHITE) ? game.getPlayerBlack() : game.getPlayerWhite()));

        final List<P> expect = List.of(new P(9, 9, 6), new P(10, 10, 4), new P(4, 4, 16));
        final List<P> dontExpect = List.of(new P(11, 11, 2), new P(12, 12, 0));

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
        final HexCell blocker = board.getHexCell(10, 10, 4);
        origin.setPiece(new Bishop(player));
        blocker.setPiece(new Pawn(player));

        final List<P> expect = List.of(new P(9, 9, 6), new P(4, 4, 16));
        final List<P> dontExpect = List.of(new P(10, 10, 4), new P(11, 11, 2), new P(12, 12, 0));

        test(origin, expect, dontExpect);
    }
}