package jchess;

import jchess.core.CoreUser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;

import java.util.List;
import java.util.Map;

public abstract class PieceMoveTest {
    final CoreUser white = new CoreUser("white");
    final CoreUser black = new CoreUser("black");
    final CoreUser red = new CoreUser("red");

    protected Map<Color, Player> players;
    protected Game game;
    protected Chessboard board;

    // create clean board for each test
    @BeforeEach
    void setUp() {
        this.game = new Game(white, black, red);

        this.board = this.game.getChessboard();
        this.board.getCells().forEach(HexCell::removePiece);

        this.players = Map.of(Color.WHITE, this.game.getPlayerWhite(),
                Color.BLACK, this.game.getPlayerBlack(),
                Color.RED, this.game.getPlayerRed());
    }

    void test(final HexCell origin, final List<P> expect, final List<P> dontExpect) {
        final List<HexCell> expectedCells = expect.stream().map(p -> board.getHexCell(p.a, p.b, p.c)).toList();
        final List<HexCell> unexpectedCells = dontExpect.stream().map(p -> board.getHexCell(p.a, p.b, p.c)).toList();

        final List<HexCell> targets = board.getPossibleMoves(game.getActivePlayer(), origin);

        for (final HexCell cell : expectedCells) {
            Assertions.assertTrue(targets.contains(cell), "Expected " + cell + " to be possible target.");
        }
        for (final HexCell cell : unexpectedCells) {
            Assertions.assertFalse(targets.contains(cell), "Did not expect " + cell + " to be possible target.");
        }
    }

    record P(int a, int b, int c) {
    }
}
