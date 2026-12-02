/*
 * My Project
 */

package position;

public record SourceRange(Position start, Position end) {
    public static SourceRange at(Position position) {
        return new SourceRange(position, position);
    }

    public static SourceRange at(int line, int column) {
        return at(new Position(line, column));
    }

    public static SourceRange covering(SourceRange first, SourceRange last) {
        return new SourceRange(first.start(), last.end());
    }

    @Override
    public String toString() {
        if (start == null || end == null) {
            return "at an unknown position";
        }
        return "from " + start.describe() + " to " + end.describe();
    }
}
