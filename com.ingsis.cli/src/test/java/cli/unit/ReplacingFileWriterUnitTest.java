/*
 * My Project
 */

package cli.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import cli.ReplacingFileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReplacingFileWriterUnitTest {
    @TempDir Path dir;

    @Test
    @DisplayName(
            "Given: an existing file | When: writing and closing without commit | Then: the file"
                    + " is untouched and no temp file is left")
    void close_whenNotCommitted_thenKeepsTargetAndRemovesTemp() throws IOException {
        // Given
        Path target = Files.writeString(dir.resolve("out.ps"), "original");

        // When
        try (ReplacingFileWriter writer = ReplacingFileWriter.open(target.toFile())) {
            writer.write("discarded");
        }

        // Then
        assertEquals("original", Files.readString(target));
        assertFalse(Files.exists(dir.resolve(".out.ps.tmp")));
    }

    @Test
    @DisplayName(
            "Given: an existing file with custom permissions | When: committing | Then: the"
                    + " content is replaced and the permissions are kept")
    void close_whenCommitted_thenReplacesContentKeepingPermissions() throws IOException {
        // Given
        Path target = Files.writeString(dir.resolve("out.ps"), "original");
        boolean posix = Files.getFileStore(target).supportsFileAttributeView("posix");
        if (posix) {
            Files.setPosixFilePermissions(target, PosixFilePermissions.fromString("rw-r-----"));
        }

        // When
        try (ReplacingFileWriter writer = ReplacingFileWriter.open(target.toFile())) {
            writer.write("replaced");
            writer.commit();
        }

        // Then
        assertEquals("replaced", Files.readString(target));
        assertFalse(Files.exists(dir.resolve(".out.ps.tmp")));
        if (posix) {
            assertEquals(
                    "rw-r-----",
                    PosixFilePermissions.toString(Files.getPosixFilePermissions(target)));
        }
    }

    @Test
    @DisplayName(
            "Given: a file that does not exist yet | When: committing | Then: it is created with"
                    + " the written content")
    void close_whenTargetIsNew_thenCreatesIt() throws IOException {
        // Given
        Path target = dir.resolve("new.ps");

        // When
        try (ReplacingFileWriter writer = ReplacingFileWriter.open(target.toFile())) {
            writer.write("content");
            writer.commit();
        }

        // Then
        assertEquals("content", Files.readString(target));
    }
}
