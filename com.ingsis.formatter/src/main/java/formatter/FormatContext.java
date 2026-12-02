/*
 * My Project
 */

package formatter;

public record FormatContext(
        int indentLevel,
        Integer indentSpaces,
        Boolean spaceBeforeColon,
        Boolean spaceAfterColon,
        Boolean spaceAroundEquals,
        Boolean spaceAroundOperators,
        Boolean lineBreakAfterStatement,
        Integer lineBreaksAfterPrintln,
        Boolean singleSpaceSeparation,
        Boolean ifBraceSameLine,
        Boolean ifBraceBelowLine,
        Boolean spaceAfterComma,
        Integer lineBreaksBeforePrintln) {

    public FormatContext(
            int indentLevel,
            Integer indentSpaces,
            Boolean spaceBeforeColon,
            Boolean spaceAfterColon,
            Boolean spaceAroundEquals,
            Boolean spaceAroundOperators,
            Boolean lineBreakAfterStatement,
            Integer lineBreaksAfterPrintln,
            Boolean singleSpaceSeparation,
            Boolean ifBraceSameLine,
            Boolean ifBraceBelowLine,
            Boolean spaceAfterComma) {
        this(
                indentLevel,
                indentSpaces,
                spaceBeforeColon,
                spaceAfterColon,
                spaceAroundEquals,
                spaceAroundOperators,
                lineBreakAfterStatement,
                lineBreaksAfterPrintln,
                singleSpaceSeparation,
                ifBraceSameLine,
                ifBraceBelowLine,
                spaceAfterComma,
                null);
    }

    public FormatContext(
            int indentLevel,
            Integer indentSpaces,
            Boolean spaceBeforeColon,
            Boolean spaceAfterColon,
            Boolean spaceAroundEquals,
            Boolean spaceAroundOperators,
            Boolean lineBreakAfterStatement,
            Integer lineBreaksAfterPrintln,
            Boolean singleSpaceSeparation,
            Boolean ifBraceSameLine,
            Boolean ifBraceBelowLine) {
        this(
                indentLevel,
                indentSpaces,
                spaceBeforeColon,
                spaceAfterColon,
                spaceAroundEquals,
                spaceAroundOperators,
                lineBreakAfterStatement,
                lineBreaksAfterPrintln,
                singleSpaceSeparation,
                ifBraceSameLine,
                ifBraceBelowLine,
                true);
    }

    public FormatContext() {
        this(0, 4, false, true, true, true, false, 1, false, true, false, true);
    }

    public int getIndentSpaces() {
        return indentSpaces != null ? indentSpaces : 4;
    }
}
