package jchess;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

public class QueenMoveTest extends PieceMoveTest {
    @ParameterizedTest
    @EnumSource(Color.class)
    void testMove(final Color color) {
        final Player player = this.players.get(color);
        while (!this.game.getActivePlayer().equals(player)) {
            this.game.switchActivePlayer();
        }

        final HexCell origin = board.getHexCell(8, 8, 8);
        origin.setPiece(new Queen(player));

        final List<P> expect = List.of(
                new P(0, 16, 8), new P(0, 8, 16),
                new P(8, 0, 16), new P(8, 16, 0),
                new P(16, 0, 8), new P(16, 8, 0),
                new P(12, 0, 12), new P(4, 16, 4),
                new P(0, 12, 12), new P(16, 4, 4),
                new P(12, 12, 0), new P(4, 4, 16));
        final List<P> dontExpect = List.of(new P(8, 8, 8));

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
        final HexCell target = board.getHexCell(10, 8, 6);
        origin.setPiece(new Queen(player));
        target.setPiece(new Pawn((color == Color.WHITE) ? game.getPlayerBlack() : game.getPlayerWhite()));

        final List<P> expect = List.of(new P(10, 8, 6), new P(0, 8, 16));
        final List<P> dontExpect = List.of(new P(11, 8, 5), new P(16, 8, 0));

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
        final HexCell blocker = board.getHexCell(10, 8, 6);
        origin.setPiece(new Queen(player));
        blocker.setPiece(new Pawn(player));

        final List<P> expect = List.of(new P(9, 8, 7), new P(0, 8, 16));
        final List<P> dontExpect = List.of(new P(10, 8, 6), new P(11, 8, 5), new P(16, 8, 0));

        test(origin, expect, dontExpect);
    }
}
