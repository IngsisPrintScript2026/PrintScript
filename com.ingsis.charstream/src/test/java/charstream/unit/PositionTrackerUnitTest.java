/*
 * My Project
 */

package charstream.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import charstream.PositionTracker;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PositionTrackerUnitTest {

    @Test
    @DisplayName("Given: PositionTracker | When: advancing standard char | Then: column increments")
    void positionTracker_whenAdvancingStandardChar_thenIncrementsColumn() {
        PositionTracker tracker = new PositionTracker();
        assertEquals(1, tracker.getLine());
        assertEquals(1, tracker.getColumn());

        PositionTracker next = tracker.advance('a');

        assertEquals(1, next.getLine());
        assertEquals(2, next.getColumn());
    }

    @Test
    @DisplayName(
            "Given: PositionTracker | When: advancing newline | Then: line increments and column"
                    + " resets")
    void positionTracker_whenAdvancingNewline_thenIncrementsLineAndResetsColumn() {
        PositionTracker tracker = new PositionTracker().advance('a');

        PositionTracker nextLine = tracker.advance('\n');

        assertEquals(2, nextLine.getLine());
        assertEquals(1, nextLine.getColumn());
    }

    @Test
    @DisplayName(
            "Given: PositionTracker | When: advancing carriage return | Then: line increments and"
                    + " column resets")
    void positionTracker_whenAdvancingCarriageReturn_thenIncrementsLineAndResetsColumn() {
        PositionTracker tracker = new PositionTracker();

        PositionTracker cr = tracker.advance('\r');

        assertEquals(2, cr.getLine());
        assertEquals(1, cr.getColumn());
    }

    @Test
    @DisplayName(
            "Given: PositionTracker | When: advancing CRLF sequence | Then: maintains same line"
                    + " without duplicate increment")
    void
            positionTracker_whenAdvancingCrlfSequence_thenMaintainsSameLineWithoutDuplicateIncrement() {
        PositionTracker cr = new PositionTracker().advance('\r');
        assertEquals(2, cr.getLine());

        PositionTracker crlf = cr.advance('\n');

        assertEquals(2, crlf.getLine());
        assertEquals(1, crlf.getColumn());
    }
}
