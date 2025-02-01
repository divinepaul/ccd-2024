package jchess;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class Infiltrator extends Piece {
    private final Game game;

    public Infiltrator(final Player player, final Game game) {
        super(player, PieceType.INFILTRATOR);
        this.game = game;
    }

    // the infiltrator has the rook's move set with the distinction that it cannot capture pieces
    @Override
    boolean reachable(final RelativePosition delta, final Predicate<RelativePosition> isOccupied) {
        if (isOccupied.test(delta)) {
            return false;
        }

        return Rook.canReach(delta, isOccupied);
    }

    @Override
    void onMove(final HexCell oldCell, final HexCell newCell) {
        final Optional<Player> optionalPlayer = isOnBaselineOf(newCell);
        optionalPlayer.ifPresent(player -> {
            if (player.equals(this.getPlayer())) {
                return;
            }
            this.freeBestPieceFrom(player).ifPresentOrElse(newCell::setPiece, newCell::removePiece);
        });
    }

    private Optional<Player> isOnBaselineOf(final HexCell cell) {
        if (cell.getA() == 0) {
            return Optional.of(this.game.getPlayerBlack());
        }
        if (cell.getB() == 0) {
            return Optional.of(this.game.getPlayerWhite());
        }
        if (cell.getC() == 0) {
            return Optional.of(this.game.getPlayerRed());
        }

        return Optional.empty();
    }

    private Optional<Piece> freeBestPieceFrom(final Player opponent) {
        final List<Piece> capturedPieces = this.game.getCapturedPieces(opponent);
        final Optional<Piece> bestPiece = capturedPieces.stream()
                .filter(piece -> piece.getPlayer().equals(this.getPlayer()))
                .max(Piece::compareTo);

        bestPiece.ifPresent(capturedPieces::remove);
        return bestPiece;
    }
}
