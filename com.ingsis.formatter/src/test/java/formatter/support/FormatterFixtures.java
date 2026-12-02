/*
 * My Project
 */

package formatter.support;

import formatter.FormatContext;
import formatter.TokenStreamFormatter;
import formatter.config.YamlFormatRulesLoader;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import result.CorrectResult;
import result.Result;

public final class FormatterFixtures {
    private FormatterFixtures() {}

    public static InputStream stream(String text) {
        return new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8));
    }

    public static FormatContext context(String yaml) {
        return YamlFormatRulesLoader.loadFromYaml(stream(yaml));
    }

    public static String format(String yaml, String source) {
        Result<String> result = new TokenStreamFormatter(context(yaml)).format(stream(source));
        return switch (result) {
            case CorrectResult<String>(String text) -> text;
            case result.IncorrectResult<String>(String error) -> error;
        };
    }
}
