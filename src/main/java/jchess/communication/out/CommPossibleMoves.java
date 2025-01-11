package jchess.communication.out;

import java.util.List;

/**
 * Serialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "possibleMoves": "CommMovementTargets[]"
 * }
 *}
 *
 * @see CommMovementTargets
 */
public class CommPossibleMoves {
    private final List<CommMovementTargets> possibleMoves;

    public CommPossibleMoves(final List<CommMovementTargets> possibleMoves) {
        this.possibleMoves = possibleMoves;
    }

    public List<CommMovementTargets> getPossibleMoves() {
        return this.possibleMoves;
    }
}
