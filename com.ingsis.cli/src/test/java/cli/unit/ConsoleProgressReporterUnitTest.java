/*
 * My Project
 */

package cli.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cli.ConsoleProgressReporter;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConsoleProgressReporterUnitTest {
    private ByteArrayOutputStream console;
    private PrintStream out;

    @BeforeEach
    void setUp() {
        console = new ByteArrayOutputStream();
        out = new PrintStream(console, true, StandardCharsets.UTF_8);
    }

    private String printed() {
        return console.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName(
            "Given: a source of 200 characters | When: 50 were read | Then: shows 25% on the"
                    + " progress line")
    void reporter_whenQuarterRead_thenShowsTwentyFivePercent() {
        ConsoleProgressReporter reporter = new ConsoleProgressReporter(out, 200);

        reporter.onCharactersRead(50);

        assertEquals("\rParsing: 25%", printed());
    }

    @Test
    @DisplayName(
            "Given: a percentage already shown | When: more characters arrive within the same"
                    + " percentage | Then: the line is not redrawn")
    void reporter_whenPercentageDoesNotChange_thenDoesNotRedraw() {
        ConsoleProgressReporter reporter = new ConsoleProgressReporter(out, 1000);
        reporter.onCharactersRead(10);

        reporter.onCharactersRead(11);

        assertEquals("\rParsing: 1%", printed());
    }

    @Test
    @DisplayName(
            "Given: a progress line on screen | When: clearing it | Then: the line is erased so"
                    + " program output does not mix with it")
    void reporter_whenCleared_thenErasesLine() {
        ConsoleProgressReporter reporter = new ConsoleProgressReporter(out, 10);
        reporter.onCharactersRead(5);

        reporter.clear();

        assertTrue(printed().endsWith("\r"));
        assertTrue(printed().contains("\r" + " ".repeat(13) + "\r"));
    }

    @Test
    @DisplayName(
            "Given: a cleared progress line | When: more characters are read | Then: the line is"
                    + " drawn again")
    void reporter_whenReadAfterClear_thenRedraws() {
        ConsoleProgressReporter reporter = new ConsoleProgressReporter(out, 10);
        reporter.onCharactersRead(5);
        reporter.clear();

        reporter.onCharactersRead(5);

        assertTrue(printed().endsWith("\rParsing: 50%"));
    }

    @Test
    @DisplayName(
            "Given: parsing that started | When: finishing | Then: shows 100% and ends the line")
    void reporter_whenFinished_thenShowsHundredPercentAndNewLine() {
        ConsoleProgressReporter reporter = new ConsoleProgressReporter(out, 10);
        reporter.onCharactersRead(3);

        reporter.finish();

        assertTrue(printed().endsWith("\rParsing: 100%" + System.lineSeparator()));
    }

    @Test
    @DisplayName(
            "Given: nothing was parsed (empty source) | When: finishing or clearing | Then:"
                    + " nothing is printed")
    void reporter_whenNothingWasRead_thenPrintsNothing() {
        ConsoleProgressReporter reporter = new ConsoleProgressReporter(out, 0);

        reporter.clear();
        reporter.finish();

        assertEquals("", printed());
    }
}
