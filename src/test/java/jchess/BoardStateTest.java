package jchess;

import jchess.core.CoreUser;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class BoardStateTest {

    private final CoreUser white = new CoreUser("white");
    private final CoreUser black = new CoreUser("black");
    private final CoreUser red = new CoreUser("red");

    @Test
    void testInitialBoardState() {
        final Game game = new Game(white, black, red);

        for (final Color color : Color.values()) {
            testPieceCount(game, PieceType.KING, color, 1);
            testPieceCount(game, PieceType.QUEEN, color, 1);
            testPieceCount(game, PieceType.KNIGHT, color, 2);
            testPieceCount(game, PieceType.BISHOP, color, 2);
            testPieceCount(game, PieceType.ROOK, color, 2);
            testPieceCount(game, PieceType.INFILTRATOR, color, 1);
            testPieceCount(game, PieceType.PAWN, color, 19);
        }
    }

    private static void testPieceCount(final Game game, final PieceType pieceType, final Color color, final int expected) {
        final long count = game.getChessboard().getCells().stream()
                .flatMap(cell -> cell.getPiece().stream())
                .filter(piece -> piece.getType() == pieceType)
                .filter(king -> king.getPlayer().getColor() == color)
                .count();

        Assertions.assertEquals(expected, count, String.format("Expected %d %s %s, but board has %d", expected, color, pieceType, count));
    }
}
