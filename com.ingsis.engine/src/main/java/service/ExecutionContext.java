/*
 * My Project
 */

package service;

import engine.InputSupplier;
import engine.OutputEmitter;
import java.io.InputStream;
import java.util.Map;
import version.Version;

/**
 * envs: the variables readEnv sees. Null means the process environment (the CLI); a map isolates
 * the snippet from the host (the Snippet Searcher engine passes the test's or user's envs).
 */
public record ExecutionContext(
        Version version,
        OutputEmitter emitter,
        InputSupplier supplier,
        InputStream in,
        Map<String, String> envs) {

    public ExecutionContext(
            Version version, OutputEmitter emitter, InputSupplier supplier, InputStream in) {
        this(version, emitter, supplier, in, null);
    }
}
