/*
 * My Project
 */

package metaChar;

import position.Position;

public final class MetaCharStringBuilder {
    private final StringBuilder builder = new StringBuilder();

    private Position position = new Position(-1, -1);
    private Position endPosition = new Position(-1, -1);

    public MetaCharStringBuilder append(MetaCharacter metaCharacter) {
        if (builder.isEmpty()) {
            this.position = metaCharacter.position();
        }
        this.endPosition = metaCharacter.position();
        this.builder.append(metaCharacter.character());
        return this;
    }

    public String buildString() {
        return this.builder.toString();
    }

    public Position getStartPosition() {
        return this.position;
    }

    public Position getEndPosition() {
        return this.endPosition;
    }

    public boolean isEmpty() {
        return builder.isEmpty();
    }
}
