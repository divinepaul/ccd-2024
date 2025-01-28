package jchess.communication.out;

import jchess.core.CoreGame;
import jchess.core.CoreUser;

import java.math.BigInteger;
import java.util.List;
import java.util.Optional;

/**
 * Serialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "id": "number",
 *     "userIdWhite": "number",
 *     "userIdBlack": "number",
 *     "userIdRed": "number",
 *     "activeUserId": "number",
 *     "occupiedCells": "CommCell[]",
 *     "userWhiteBank": "CommPiece[]",
 *     "userBlackBank": "CommPiece[]",
 *     "userRedBank": "CommPiece[]"
 * }
 *}
 *
 * @see CommCell
 */
public class CommGame extends CommObject {
    private final BigInteger userIdWhite;
    private final BigInteger userIdBlack;
    private final BigInteger userIdRed;
    private final BigInteger activeUserId;
    private final List<CommCell> occupiedCells;
    // TODO track who took whose pieces
    private final List<CommPiece> userWhiteBank = List.of();
    private final List<CommPiece> userBlackBank = List.of();
    private final List<CommPiece> userRedBank = List.of();

    public CommGame(final CoreGame coreGame) {
        super(coreGame);

        this.userIdWhite = coreGame.getUserWhite().getId();
        this.userIdBlack = coreGame.getUserBlack().getId();
        this.userIdRed = coreGame.getUserRed().getId();
        this.activeUserId = coreGame.getActiveUser().getId();

        this.occupiedCells = coreGame.getGame().getChessboard().getCells().stream()
                .filter(cell -> cell.getPiece().isPresent())
                .flatMap(cell -> {
                    final CoreUser user = cell.getPiece().get().getPlayer().getUser();
                    final Optional<CommPieceType> piece = CommPieceType.fromPieceType(cell.getPiece().get().getType());

                    return piece.map(commPieceType -> new CommCell(cell, new CommPiece(user, commPieceType)))
                            .stream();
                })
                .toList();
    }

    public BigInteger getUserIdWhite() {
        return userIdWhite;
    }

    public BigInteger getUserIdBlack() {
        return userIdBlack;
    }

    public BigInteger getUserIdRed() {
        return userIdRed;
    }

    public BigInteger getActiveUserId() {
        return this.activeUserId;
    }

    public List<CommCell> getOccupiedCells() {
        return this.occupiedCells;
    }
}
