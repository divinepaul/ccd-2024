package jchess.communication.out;

import jchess.core.CoreGame;

import java.util.List;

/**
 * Serialization type for JSON:
 * {@snippet lang = JSON:
 * {
 *     "id": "number",
 *     "activeUser": "number",
 *     "added": "CommCell[]",
 *     "removed": "CommCell[]",
 *     "changed": "CommCell[]"
 * }
 *}
 *
 * @see CommCell
 */
public class CommGameUpdate extends CommObject {
    private final List<CommCell> added;
    private final List<CommCell> removed;
    private final List<CommCell> changed;
    private final int activeUser;

    public CommGameUpdate(final CoreGame coreGame, final List<CommCell> added, final List<CommCell> removed, final List<CommCell> changed, final int activeUser) {
        super(coreGame);
        this.added = added;
        this.removed = removed;
        this.changed = changed;
        this.activeUser = activeUser;
    }

    public List<CommCell> getAdded() {
        return this.added;
    }

    public List<CommCell> getRemoved() {
        return this.removed;
    }

    public List<CommCell> getChanged() {
        return this.changed;
    }

    public int getActiveUser() {
        return this.activeUser;
    }
}
