package jchess.communication.out;

import jchess.communication.bidirectional.CellPosition;

import java.util.List;

/**
 * Serialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "origin": "CellPosition",
 *     "targets": "CellPosition[]"
 * }
 *}
 *
 * @see CellPosition
 */
public class CommPossibleMoves implements JsonSerializable {
    private final CellPosition origin;
    private final List<CellPosition> targets;

    public CommPossibleMoves(final CellPosition origin, final List<CellPosition> targets) {
        this.origin = new CellPosition(origin.getA(), origin.getB(), origin.getC());
        this.targets = targets.stream()
                .map(hc -> new CellPosition(hc.getA(), hc.getB(), hc.getC()))
                .toList();
    }

    public CellPosition getOrigin() {
        return this.origin;
    }

    public List<CellPosition> getTargets() {
        return this.targets;
    }
}
