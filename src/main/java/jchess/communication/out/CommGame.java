package jchess.communication.out;

import jchess.Piece;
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
    private final List<CommPiece> userWhiteBank;
    private final List<CommPiece> userBlackBank;
    private final List<CommPiece> userRedBank;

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

        this.userWhiteBank = mapPieceBank(coreGame.getUserWhite(), coreGame.getGame().getCapturedPieces(coreGame.getGame().getPlayerWhite()));
        this.userBlackBank = mapPieceBank(coreGame.getUserWhite(), coreGame.getGame().getCapturedPieces(coreGame.getGame().getPlayerBlack()));
        this.userRedBank = mapPieceBank(coreGame.getUserRed(), coreGame.getGame().getCapturedPieces(coreGame.getGame().getPlayerRed()));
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

    public List<CommPiece> getUserWhiteBank() {
        return this.userWhiteBank;
    }

    public List<CommPiece> getUserBlackBank() {
        return this.userBlackBank;
    }

    public List<CommPiece> getUserRedBank() {
        return this.userRedBank;
    }

    private List<CommPiece> mapPieceBank(final CoreUser user, final List<Piece> cells) {
        return cells.stream()
                .flatMap(piece -> CommPieceType.fromPieceType(piece.getType()).stream())
                .map(piece -> new CommPiece(user, piece))
                .toList();
    }
}
