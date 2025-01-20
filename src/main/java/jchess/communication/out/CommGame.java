package jchess.communication.out;

import jchess.core.CoreGame;
import jchess.core.CoreUser;

import java.math.BigInteger;
import java.util.List;

/**
 * Serialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "id": "number",
 *     "users": "number[]",
 *     "activeUser": "number",
 *     "occupiedCells": "CommCell[]"
 * }
 *}
 *
 * @see CommCell
 */
public class CommGame extends CommObject {
    private final List<BigInteger> userIds;
    private final BigInteger activeUserId;
    private final List<CommCell> occupiedCells;

    public CommGame(final CoreGame coreGame) {
        super(coreGame);
        this.userIds = coreGame.getUsers().stream().map(CoreUser::getId).toList();
        this.activeUserId = coreGame.getActiveUser().getId();
        // TODO 2nd milestone: this is just a placeholder for the 1st milestone as the actual game still needs to be implemented
        this.occupiedCells = List.of(
                new CommCell(5, 14, 5, CommPieceType.KING, this.userIds.get(0)),
                new CommCell(5, 5, 14, CommPieceType.KING, this.userIds.get(1)),
                new CommCell(14, 5, 5, CommPieceType.KING, this.userIds.get(2))
        );
    }

    public List<BigInteger> getUserIds() {
        return this.userIds;
    }

    public BigInteger getActiveUserId() {
        return this.activeUserId;
    }

    public List<CommCell> getOccupiedCells() {
        return this.occupiedCells;
    }
}
