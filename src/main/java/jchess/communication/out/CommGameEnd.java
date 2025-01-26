package jchess.communication.out;

import jchess.core.CoreGame;
import jchess.core.CoreUser;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

public class CommGameEnd implements JsonSerializable {
    private final BigInteger id;
    private final BigInteger checkingPlayerId;
    private final BigInteger checkedPlayerId;
    private final List<CommCell> occupiedCells;

    public CommGameEnd(final CoreGame game, final CoreUser checking, final CoreUser checked) {
        this.id = game.getId();
        this.checkingPlayerId = checking.getId();
        this.checkedPlayerId = checked.getId();

        this.occupiedCells = game.getGame().getChessboard().getCells().stream()
                .filter(cell -> cell.getPiece().isPresent())
                .flatMap(cell -> {
                    final CoreUser user = cell.getPiece().get().getPlayer().getUser();
                    final Optional<CommPieceType> piece = CommPieceType.fromPieceType(cell.getPiece().get().getType());

                    return piece.map(commPieceType -> new CommCell(cell, new CommPiece(user, commPieceType)))
                            .stream();
                })
                .toList();
    }

    public BigInteger getId() {
        return this.id;
    }

    public BigInteger getCheckingPlayerId() {
        return this.checkingPlayerId;
    }

    public BigInteger getCheckedPlayerId() {
        return this.checkedPlayerId;
    }

    public List<CommCell> getOccupiedCells() {
        return this.occupiedCells;
    }
}
