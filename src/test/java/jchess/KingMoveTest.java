package jchess;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

public class KingMoveTest extends PieceMoveTest {
    @ParameterizedTest
    @EnumSource(Color.class)
    void testMove(final Color color) {
        final Player player = this.players.get(color);
        while (!this.game.getActivePlayer().equals(player)) {
            this.game.switchActivePlayer();
        }

        final HexCell origin = board.getHexCell(8, 8, 8);
        origin.setPiece(new King(player));

        final List<P> expect = List.of(
                new P(7, 10, 7), new P(9, 6, 9),
                new P(7, 7, 10), new P(9, 9, 6),
                new P(10, 7, 7), new P(6, 9, 9),
                new P(7, 9, 8), new P(8, 9, 7),
                new P(9, 8, 7), new P(7, 8, 9),
                new P(8, 7, 9), new P(9, 7, 8));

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
        final HexCell target = board.getHexCell(9, 8, 7);
        origin.setPiece(new King(player));
        target.setPiece(new Pawn((color == Color.WHITE) ? game.getPlayerBlack() : game.getPlayerWhite()));

        final List<P> expect = List.of(new P(9, 8, 7));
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
        final HexCell blocker = board.getHexCell(9, 8, 7);
        origin.setPiece(new King(player));
        blocker.setPiece(new Pawn(player));

        final List<P> expect = List.of();
        final List<P> dontExpect = List.of(new P(9, 8, 7));

        test(origin, expect, dontExpect);
    }
}
