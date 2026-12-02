/*
 * My Project
 */

package service;

import java.io.InputStream;
import progress.ProgressListener;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import semantic.environment.SemanticEnvironment;
import version.Version;

public class ValidationService {
    static final String SUCCESS_MESSAGE = "Validation successful: Syntax and semantics are valid.";

    private final ProgressListener progress;

    public ValidationService(ProgressListener progress) {
        this.progress = progress;
    }

    public ValidationService() {
        this(ProgressListener.NONE);
    }

    public Result<String> validate(Version version, InputStream in) {
        try {
            Result<Void> res =
                    StatementPipeline.forEach(
                            new StatementPipeline(version, progress)
                                    .statements(in, new SemanticEnvironment(), env -> {}),
                            statement -> Result.success(null));
            return switch (res) {
                case IncorrectResult<Void>(String err) -> Result.failure(err);
                case CorrectResult<Void> ok -> Result.success(SUCCESS_MESSAGE);
            };
        } catch (RuntimeException e) {
            return Result.failure("Validation error: " + e.getMessage());
        }
    }
}
