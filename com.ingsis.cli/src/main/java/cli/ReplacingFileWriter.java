/*
 * My Project
 */

package cli;

import java.io.File;
import java.io.FilterWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

// Escribe en un temporal al lado del destino y solo lo reemplaza si la operación terminó bien
// (commit). Así "-o" puede ser el mismo archivo que "-i": el destino no se trunca mientras se lee,
// y si algo falla el original queda intacto.
public final class ReplacingFileWriter extends FilterWriter {
    private final Path target;
    private final Path temp;
    private boolean committed;

    private ReplacingFileWriter(Path target, Path temp) throws IOException {
        super(Files.newBufferedWriter(temp, StandardCharsets.UTF_8));
        this.target = target;
        this.temp = temp;
    }

    public static ReplacingFileWriter open(File output) throws IOException {
        Path target = output.toPath().toAbsolutePath();
        return new ReplacingFileWriter(
                target, target.resolveSibling("." + target.getFileName() + ".tmp"));
    }

    public void commit() {
        committed = true;
    }

    @Override
    public void close() throws IOException {
        super.close();
        if (committed) {
            keepPermissionsOf(target);
            replace();
        } else {
            Files.deleteIfExists(temp);
        }
    }

    private void keepPermissionsOf(Path original) throws IOException {
        if (Files.exists(original) && Files.getFileStore(temp).supportsFileAttributeView("posix")) {
            Files.setPosixFilePermissions(temp, Files.getPosixFilePermissions(original));
        }
    }

    private void replace() throws IOException {
        try {
            Files.move(
                    temp,
                    target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
