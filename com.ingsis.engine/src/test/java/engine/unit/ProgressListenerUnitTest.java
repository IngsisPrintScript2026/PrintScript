/*
 * My Project
 */

package engine.unit;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import progress.ProgressListener;

class ProgressListenerUnitTest {

    @Test
    @DisplayName(
            "Given: the NONE listener | When: reporting, clearing and finishing | Then: it is a"
                    + " silent no-op")
    void none_whenNotified_thenDoesNothing() {
        ProgressListener listener = ProgressListener.NONE;

        assertDoesNotThrow(
                () -> {
                    listener.onCharactersRead(42);
                    listener.clear();
                    listener.finish();
                });
    }
}
