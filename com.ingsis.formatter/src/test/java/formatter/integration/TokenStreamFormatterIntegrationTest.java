/*
 * My Project
 */

package formatter.integration;

import static formatter.support.FormatterFixtures.format;
import static formatter.support.FormatterFixtures.stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import formatter.TokenStreamFormatter;
import java.io.StringWriter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import result.CorrectResult;
import result.Result;

class TokenStreamFormatterIntegrationTest {
    private static final String NO_OPTIONS = "{}";
    private static final String IF_ELSE = "if(true){println(\"a\");}else{println(\"b\");}";

    @Test
    @DisplayName(
            "Given: the default formatter | When: formatting a glued declaration | Then: spaces"
                    + " after ':' and around '=' and ends with a newline")
    void formatter_whenDefaultContext_thenFormatsDeclaration() {
        TokenStreamFormatter formatter = new TokenStreamFormatter();

        Result<String> result = formatter.format(stream("let x:number=42;"));

        assertEquals("let x: number = 42;", ((CorrectResult<String>) result).value());
    }

    @Test
    @DisplayName(
            "Given: the default formatter and a writer | When: formatting a declaration | Then: the"
                    + " formatted text is written to the writer")
    void formatter_whenFormattingToWriter_thenWriterHasFormattedText() {
        TokenStreamFormatter formatter = new TokenStreamFormatter();
        StringWriter writer = new StringWriter();

        Result<String> result = formatter.format(stream("let x:number=42;"), writer);

        assertTrue(result.isCorrect());
        assertEquals("let x: number = 42;", writer.toString());
    }

    @Test
    @DisplayName(
            "Given: space before colon on and after colon off | When: formatting a declaration |"
                    + " Then: writes 'x :number'")
    void formatter_whenSpaceBeforeColonOnly_thenSpacesBeforeColon() {
        String yaml =
                "enforce-spacing-before-colon-in-declaration: true\n"
                        + "enforce-spacing-after-colon-in-declaration: false";

        String output = format(yaml, "let x: number = 1;");

        assertEquals("let x :number = 1;", output);
    }

    @Test
    @DisplayName(
            "Given: no spaces around the colon | When: formatting a declaration with spaced colon |"
                    + " Then: glues the colon")
    void formatter_whenColonSpacingDisabled_thenGluesColon() {
        String yaml =
                "enforce-spacing-before-colon-in-declaration: false\n"
                        + "enforce-spacing-after-colon-in-declaration: false";

        String output = format(yaml, "let x : number = 1;");

        assertEquals("let x:number = 1;", output);
    }

    @Test
    @DisplayName(
            "Given: spacing around equals enabled and colon unset | When: formatting a glued"
                    + " declaration | Then: spaces only the '='")
    void formatter_whenEqualsSpacingEnabled_thenSpacesOnlyEquals() {
        String yaml = "enforce-spacing-around-equals: true";

        String output = format(yaml, "let x:number=1;");

        assertEquals("let x:number = 1;", output);
    }

    @Test
    @DisplayName(
            "Given: spacing around equals disabled | When: formatting a spaced declaration | Then:"
                    + " glues the '='")
    void formatter_whenEqualsSpacingDisabled_thenGluesEquals() {
        String yaml = "enforce-spacing-around-equals: false";

        String output = format(yaml, "let x: number = 1;");

        assertEquals("let x: number=1;", output);
    }

    @Test
    @DisplayName(
            "Given: a config that tries to disable operator spaces | When: formatting glued"
                    + " arithmetic | Then: operators are always surrounded by one space")
    void formatter_whenOperatorsGlued_thenAlwaysSpacesThem() {
        String yaml = "mandatory-space-surrounding-operations: false";

        String output = format(yaml, "let r:number=1*2+3/4-5;");

        assertEquals("let r:number=1 * 2 + 3 / 4 - 5;", output);
    }

    @Test
    @DisplayName(
            "Given: no options | When: tokens are separated by runs of spaces | Then: collapses"
                    + " them to a single space")
    void formatter_whenSeveralSpaces_thenCollapsesToOne() {
        String source = "let    x:    number   =   1;";

        String output = format(NO_OPTIONS, source);

        assertEquals("let x: number = 1;", output);
    }

    @Test
    @DisplayName("Given: no options | When: there are spaces before ';' | Then: removes them")
    void formatter_whenSpacesBeforeSemicolon_thenRemovesThem() {
        String source = "println(1)   ;";

        String output = format(NO_OPTIONS, source);

        assertEquals("println(1);", output);
    }

    @Test
    @DisplayName(
            "Given: no options | When: two statements share a line | Then: each statement ends its"
                    + " line")
    void formatter_whenStatementsShareLine_thenBreaksAfterSemicolon() {
        String source = "let a: number = 1;let b: number = 2;";

        String output = format(NO_OPTIONS, source);

        assertEquals("let a: number = 1;\nlet b: number = 2;", output);
    }

    @Test
    @DisplayName(
            "Given: no options | When: statements are separated by an empty line | Then: keeps the"
                    + " empty line")
    void formatter_whenEmptyLineBetweenStatements_thenKeepsIt() {
        String source = "let a: number = 1;\n\nlet b: number = 2;";

        String output = format(NO_OPTIONS, source);

        assertEquals("let a: number = 1;\n\nlet b: number = 2;", output);
    }

    @Test
    @DisplayName(
            "Given: no options | When: formatting a single-quoted string | Then: keeps the quotes"
                    + " as written")
    void formatter_whenSingleQuotedString_thenKeepsIt() {
        String source = "let a: string = 'hi';";

        String output = format(NO_OPTIONS, source);

        assertEquals("let a: string = 'hi';", output);
    }

    @Test
    @DisplayName(
            "Given: space after comma enabled | When: formatting glued arguments | Then: one space"
                    + " after each comma")
    void formatter_whenSpaceAfterCommaEnabled_thenSpacesArguments() {
        String yaml = "space-after-comma: true";

        String output = format(yaml, "println(1,2);");

        assertEquals("println(1, 2);", output);
    }

    @Test
    @DisplayName(
            "Given: space after comma disabled | When: formatting spaced arguments | Then: glues"
                    + " them")
    void formatter_whenSpaceAfterCommaDisabled_thenGluesArguments() {
        String yaml = "space-after-comma: false";

        String output = format(yaml, "println(1,   2);");

        assertEquals("println(1,2);", output);
    }

    @Test
    @DisplayName(
            "Given: no options | When: formatting a compact if/else | Then: braces on the same"
                    + " line, '} else {' and the author's (empty) indentation kept")
    void formatter_whenIfElseWithDefaults_thenBracesOnSameLine() {
        String source = IF_ELSE;

        String output = format(NO_OPTIONS, source);

        assertEquals("if(true) {\nprintln(\"a\");\n} else {\nprintln(\"b\");\n}", output);
    }

    @Test
    @DisplayName(
            "Given: no options | When: the '{' is on the line below the if | Then: moves it to the"
                    + " same line and keeps the author's indentation")
    void formatter_whenBraceBelowInSource_thenMovesItUp() {
        String source = "if (true)\n{\n  println(1);\n}";

        String output = format(NO_OPTIONS, source);

        assertEquals("if (true) {\n  println(1);\n}", output);
    }

    @Test
    @DisplayName(
            "Given: if-brace-below-line true | When: formatting a compact if/else | Then: each"
                    + " brace and the else go on their own line, with no indentation added")
    void formatter_whenBraceBelowLine_thenBracesOnOwnLines() {
        String yaml = "if-brace-below-line: true";

        String output = format(yaml, IF_ELSE);

        assertEquals("if(true)\n{\nprintln(\"a\");\n}\nelse\n{\nprintln(\"b\");\n}", output);
    }

    @Test
    @DisplayName(
            "Given: indent-inside-if 2 | When: formatting an if block | Then: indents the body"
                    + " with 2 spaces")
    void formatter_whenIndentTwo_thenIndentsTwoSpaces() {
        String yaml = "indent-inside-if: 2";

        String output = format(yaml, "if(true){println(\"a\");}");

        assertEquals("if(true) {\n  println(\"a\");\n}", output);
    }

    @Test
    @DisplayName(
            "Given: indent-inside-if 4 | When: formatting a badly indented if block | Then:"
                    + " re-indents the body with 4 spaces")
    void formatter_whenIndentFour_thenIndentsFourSpaces() {
        String yaml = "indent-inside-if: 4";

        String output = format(yaml, "if(true){\n println(\"a\");\n          }");

        assertEquals("if(true) {\n    println(\"a\");\n}", output);
    }

    @Test
    @DisplayName(
            "Given: indent-inside-if 2 | When: formatting nested ifs | Then: each level adds two"
                    + " spaces")
    void formatter_whenNestedIfs_thenIndentsEachLevel() {
        String yaml = "indent-inside-if: 2";

        String output = format(yaml, "if(true){if(false){println(\"a\");}}");

        assertEquals("if(true) {\n  if(false) {\n    println(\"a\");\n  }\n}", output);
    }

    @Test
    @DisplayName(
            "Given: no options | When: formatting an empty if block | Then: keeps '{}' together")
    void formatter_whenEmptyBlock_thenKeepsBracesTogether() {
        String source = "if(true){}";

        String output = format(NO_OPTIONS, source);

        assertEquals("if(true) {}", output);
    }

    @Test
    @DisplayName(
            "Given: line-breaks-before-println 0 | When: println follows empty lines | Then: the"
                    + " empty lines are removed")
    void formatter_whenNoLinesBeforePrintln_thenRemovesEmptyLines() {
        String yaml = "line-breaks-before-println: 0";

        String output = format(yaml, "let a: number = 1;\n\n\nprintln(a);");

        assertEquals("let a: number = 1;\nprintln(a);", output);
    }

    @Test
    @DisplayName(
            "Given: line-breaks-before-println 1 | When: println follows a statement | Then: one"
                    + " empty line before println")
    void formatter_whenOneLineBeforePrintln_thenLeavesOneEmptyLine() {
        String yaml = "line-breaks-before-println: 1";

        String output = format(yaml, "let a: number = 1;println(a);");

        assertEquals("let a: number = 1;\n\nprintln(a);", output);
    }

    @Test
    @DisplayName(
            "Given: line-breaks-before-println 2 | When: println follows a statement | Then: two"
                    + " empty lines before println")
    void formatter_whenTwoLinesBeforePrintln_thenLeavesTwoEmptyLines() {
        String yaml = "line-breaks-before-println: 2";

        String output = format(yaml, "let a: number = 1;println(a);");

        assertEquals("let a: number = 1;\n\n\nprintln(a);", output);
    }

    @Test
    @DisplayName(
            "Given: line-breaks-before-println 1 | When: println is the first statement | Then:"
                    + " nothing is added before it")
    void formatter_whenPrintlnIsFirstStatement_thenAddsNothingBefore() {
        String yaml = "line-breaks-before-println: 1";

        String output = format(yaml, "println(1);");

        assertEquals("println(1);", output);
    }

    @Test
    @DisplayName(
            "Given: line-breaks-after-println 1 | When: a statement follows println | Then: one"
                    + " empty line after println")
    void formatter_whenOneLineAfterPrintln_thenLeavesOneEmptyLine() {
        String yaml = "line-breaks-after-println: 1";

        String output = format(yaml, "println(1);let a: number = 1;");

        assertEquals("println(1);\n\nlet a: number = 1;", output);
    }

    @Test
    @DisplayName(
            "Given: line-breaks-after-println 0 | When: empty lines follow println | Then: they are"
                    + " removed")
    void formatter_whenNoLinesAfterPrintln_thenRemovesEmptyLines() {
        String yaml = "line-breaks-after-println: 0";

        String output = format(yaml, "println(1);\n\n\nlet a: number = 1;");

        assertEquals("println(1);\nlet a: number = 1;", output);
    }

    @Test
    @DisplayName(
            "Given: no options | When: the source has an unknown character | Then: fails with a"
                    + " formatting error wrapping the lexical error")
    void formatter_whenLexicalError_thenReturnsFormattingError() {
        String source = "let a: number = 1 @ 2;";

        String output = format(NO_OPTIONS, source);

        assertTrue(output.contains("Formatting error"));
        assertTrue(output.contains("Lexical error"));
        assertTrue(output.contains("'@'"));
    }

    @Test
    @DisplayName("Given: no options | When: the source is empty | Then: the output is empty")
    void formatter_whenSourceIsEmpty_thenOutputIsEmpty() {
        String source = "";

        String output = format(NO_OPTIONS, source);

        assertEquals("", output);
    }

    @Test
    @DisplayName(
            "Given: the assignment's sample configuration | When: formatting a small program |"
                    + " Then: every rule is applied together")
    void formatter_whenSampleConfiguration_thenAppliesAllRules() {
        String yaml =
                "enforce-spacing-before-colon-in-declaration: true\n"
                        + "enforce-spacing-after-colon-in-declaration: true\n"
                        + "enforce-spacing-around-equals: true\n"
                        + "line-breaks-before-println: 1\n"
                        + "indent-inside-if: 2";
        String source = "let x:number=2*3;if(true){x=x+1;println(x);}";

        String output = format(yaml, source);

        assertEquals(
                "let x : number = 2 * 3;\nif(true) {\n  x = x + 1;\n\n  println(x);\n}", output);
    }
}
