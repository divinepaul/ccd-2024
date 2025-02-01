package jchess;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PawnMoveTest extends PieceMoveTest {
    private static final Map<Color, List<PieceMoveTest.P>> MOVES = Map.of(
            Color.WHITE, List.of(new P(7, 9, 8), new P(8, 9, 7)),
            Color.BLACK, List.of(new P(9, 8, 7), new P(9, 7, 8)),
            Color.RED, List.of(new P(7, 8, 9), new P(8, 7, 9))
    );

    private static final Map<Color, List<PieceMoveTest.P>> INITIAL_MOVES = Map.of(
            Color.WHITE, List.of(new P(6, 10, 8), new P(8, 10, 6)),
            Color.BLACK, List.of(new P(10, 8, 6), new P(10, 6, 8)),
            Color.RED, List.of(new P(6, 8, 10), new P(8, 6, 10))
    );

    private static final Map<Color, List<PieceMoveTest.P>> CAPTURE_MOVES = Map.of(
            Color.WHITE, List.of(new P(6, 9, 9), new P(9, 9, 6)),
            Color.BLACK, List.of(new P(9, 6, 9), new P(9, 9, 6)),
            Color.RED, List.of(new P(6, 9, 9), new P(9, 6, 9))
    );

    @ParameterizedTest
    @EnumSource(Color.class)
    void testInitialMove(final Color color) {
        final Player player = this.players.get(color);
        while (!this.game.getActivePlayer().equals(player)) {
            this.game.switchActivePlayer();
        }

        final HexCell origin = board.getHexCell(8, 8, 8);
        origin.setPiece(new Pawn(player));

        final List<P> expect = new ArrayList<>();
        expect.addAll(MOVES.get(color));
        expect.addAll(INITIAL_MOVES.get(color));

        final List<PieceMoveTest.P> dontExpect = new ArrayList<>();
        dontExpect.add(new P(8, 8, 8));
        dontExpect.addAll(CAPTURE_MOVES.get(color));

        test(origin, expect, dontExpect);
    }

    @ParameterizedTest
    @EnumSource(Color.class)
    void testSecondMove(final Color color) {
        final Player player = this.players.get(color);
        while (!this.game.getActivePlayer().equals(player)) {
            this.game.switchActivePlayer();
        }

        final HexCell origin = board.getHexCell(8, 8, 8);
        final Pawn pawn = new Pawn(player);
        origin.setPiece(pawn);
        pawn.onMove(new HexCell(7, 8, 9), origin);

        final List<P> expect = MOVES.get(color);
        final List<P> dontExpect = INITIAL_MOVES.get(color);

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
        origin.setPiece(new Pawn(player));
        CAPTURE_MOVES.get(color).stream()
                .map(p -> board.getHexCell(p.a(), p.b(), p.c()))
                .forEach(c -> c.setPiece(new Pawn((color == Color.WHITE) ? game.getPlayerBlack() : game.getPlayerWhite())));

        test(origin, CAPTURE_MOVES.get(color), List.of());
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
