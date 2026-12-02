/*
 * My Project
 */

package charstream.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import charstream.CharReader;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FakeCharReaderUnitTest {

    private static class FakeCharReader implements CharReader {
        private final int fixedChar;

        public FakeCharReader(int fixedChar) {
            this.fixedChar = fixedChar;
        }

        @Override
        public int readNextChar() {
            return fixedChar;
        }

        @Override
        public void close() {}
    }

    @Test
    @DisplayName(
            "Given: FakeCharReader | When: invoking default unread method | Then: subsequent read"
                    + " returns expected char")
    void fakeCharReader_whenInvokingDefaultUnread_thenSubsequentReadReturnsExpectedChar()
            throws Exception {
        FakeCharReader fakeReader = new FakeCharReader(42);

        fakeReader.unread('a');

        assertEquals(42, fakeReader.readNextChar());
    }
}
