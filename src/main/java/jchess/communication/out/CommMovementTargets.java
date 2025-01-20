package jchess.communication.out;

import java.util.List;

public class CommMovementTargets implements JsonSerializable {
    private final CommCell origin;
    private final List<CommCell> targets;

    CommMovementTargets(final CommCell origin, final List<CommCell> targets) {
        this.origin = origin;
        this.targets = targets;
    }

    public CommCell getOrigin() {
        return this.origin;
    }

    public List<CommCell> getTargets() {
        return this.targets;
    }
}
