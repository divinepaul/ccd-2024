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
            final long kings = game.getChessboard().getCells().stream()
                    .flatMap(cell -> cell.getPiece().stream())
                    .filter(piece -> piece.getType() == PieceType.KING)
                    .filter(king -> king.getPlayer().getColor() == color)
                    .count();

            Assertions.assertEquals(1, kings, String.format("Expected 1 %s king, but board has %d", color, kings));
        }
    }
}
