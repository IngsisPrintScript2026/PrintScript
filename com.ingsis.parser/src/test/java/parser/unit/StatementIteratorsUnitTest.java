/*
 * My Project
 */

package parser.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static parser.support.Sources.token;

import iterator.IterationStep;
import iterator.SafeIterator;
import iterator.StageErrors;
import java.util.ArrayList;
import java.util.List;
import node.CallFunctionNode;
import node.StatementNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import parser.fake.FakeCallPerTokensParser;
import parser.fake.StubCallSemanticHandler;
import parser.fake.StubFailingParser;
import position.SourceRange;
import result.CorrectResult;
import result.IncorrectResult;
import result.Result;
import semantic.SemanticChecker;
import semantic.SemanticIterator;
import semantic.environment.SemanticEnvironment;
import syntactic.SyntacticIterator;
import token.TokenType;
import tokenstream.TokenStream;
import tokenstream.TokenStreamAdapter;

class StatementIteratorsUnitTest {

    private static TokenStream okThenBad() {
        return new TokenStreamAdapter(
                List.of(
                        token(TokenType.IDENTIFIER, "ok", 1),
                        token(TokenType.SEMICOLON, ";", 3),
                        token(TokenType.IDENTIFIER, "bad", 5),
                        token(TokenType.SEMICOLON, ";", 8)),
                0);
    }

    private static SyntacticIterator syntactic() {
        return new SyntacticIterator(okThenBad(), new FakeCallPerTokensParser(2));
    }

    private static SemanticChecker checkerRejecting(String name, String message) {
        return new SemanticChecker(List.of(new StubCallSemanticHandler(name, message)));
    }

    private static String nameOf(StatementNode statement) {
        return ((CallFunctionNode) statement).identifierNode().name();
    }

    private record Drained(List<String> names, String error) {}

    private static Drained drain(SafeIterator<StatementNode> iterator) {
        List<String> names = new ArrayList<>();
        SafeIterator<StatementNode> current = iterator;
        while (true) {
            Result<IterationStep<StatementNode>> pulled = current.next();
            if (pulled instanceof IncorrectResult<IterationStep<StatementNode>>(String error)) {
                return new Drained(names, error);
            }
            var step = ((CorrectResult<IterationStep<StatementNode>>) pulled).value();
            names.add(nameOf(step.value()));
            current = step.nextStream();
        }
    }

    @Test
    @DisplayName(
            "Given: two statements | When: draining the syntactic iterator | Then: yields both"
                    + " in order and then EOF")
    void syntactic_whenDrained_thenYieldsStatementsInOrderThenEof() {
        // When
        Drained drained = drain(syntactic());

        // Then
        assertEquals(List.of("ok", "bad"), drained.names());
        assertTrue(StageErrors.isEndOfInput(drained.error()));
    }

    @Test
    @DisplayName(
            "Given: a syntactic iterator | When: calling next twice on the same instance | Then:"
                    + " it is persistent and yields the same first statement")
    void syntactic_whenNextCalledTwice_thenIsPersistent() {
        // Given
        SyntacticIterator iterator = syntactic();

        // When
        var first = ((CorrectResult<IterationStep<StatementNode>>) iterator.next()).value();
        var again = ((CorrectResult<IterationStep<StatementNode>>) iterator.next()).value();

        // Then
        assertEquals("ok", nameOf(first.value()));
        assertEquals("ok", nameOf(again.value()));
    }

    @Test
    @DisplayName(
            "Given: a parser that fails | When: pulling | Then: fails with a syntactic error"
                    + " pointing at the start of the statement")
    void syntactic_whenParserFails_thenSyntacticErrorWithStatementStart() {
        // Given
        SyntacticIterator iterator =
                new SyntacticIterator(okThenBad(), new StubFailingParser<>("Unexpected token ';'"));

        // When
        Drained drained = drain(iterator);

        // Then
        assertEquals(
                "Syntactic error: Unexpected token ';' [in statement starting at line 1, column"
                        + " 1]",
                drained.error());
    }

    @Test
    @DisplayName(
            "Given: a parser error already labelled 'Syntactic error' | When: pulling | Then: the"
                    + " label is not duplicated")
    void syntactic_whenErrorAlreadyLabelled_thenNoDoublePrefix() {
        // Given
        SyntacticIterator iterator =
                new SyntacticIterator(
                        okThenBad(), new StubFailingParser<>("Syntactic error: oops"));

        // When
        String error = drain(iterator).error();

        // Then
        assertTrue(error.startsWith("Syntactic error: oops ["));
        assertFalse(error.contains("Syntactic error: Syntactic error"));
    }

    @Test
    @DisplayName(
            "Given: a parser that reports EOF | When: pulling | Then: ends with a plain EOF and no"
                    + " statements")
    void syntactic_whenParserReportsEof_thenEnds() {
        // Given
        SyntacticIterator iterator =
                new SyntacticIterator(okThenBad(), new StubFailingParser<>("EOF: no more tokens"));

        // When
        Drained drained = drain(iterator);

        // Then
        assertTrue(drained.names().isEmpty());
        assertEquals(StageErrors.END_OF_INPUT, drained.error());
    }

    @Test
    @DisplayName(
            "Given: a checker that rejects 'bad' | When: draining the semantic iterator | Then:"
                    + " 'ok' passes and 'bad' fails with a semantic error carrying its range")
    void semantic_whenCheckerRejects_thenStopsWithSemanticErrorAndRange() {
        // Given
        SemanticIterator iterator =
                new SemanticIterator(
                        syntactic(), checkerRejecting("bad", "boom"), new SemanticEnvironment());

        // When
        Drained drained = drain(iterator);

        // Then
        assertEquals(List.of("ok"), drained.names());
        assertEquals("Semantic error: boom [" + SourceRange.at(1, 5) + "]", drained.error());
    }

    @Test
    @DisplayName(
            "Given: a checker error already labelled 'Semantic error' | When: pulling | Then: the"
                    + " label is not duplicated")
    void semantic_whenErrorAlreadyLabelled_thenNoDoublePrefix() {
        // Given
        SemanticIterator iterator =
                new SemanticIterator(
                        syntactic(),
                        checkerRejecting("bad", "Semantic error: boom"),
                        new SemanticEnvironment());

        // When
        String error = drain(iterator).error();

        // Then
        assertTrue(error.startsWith("Semantic error: boom ["));
        assertFalse(error.contains("Semantic error: Semantic error"));
    }

    @Test
    @DisplayName(
            "Given: a semantic iterator with a listener | When: pulling one statement | Then: the"
                    + " listener and the next iterator get the updated environment")
    void semantic_whenStatementChecked_thenPublishesUpdatedEnvironment() {
        // Given
        SemanticEnvironment initial = new SemanticEnvironment();
        List<SemanticEnvironment> published = new ArrayList<>();
        SemanticIterator iterator =
                new SemanticIterator(
                        syntactic(), checkerRejecting("none", "unused"), initial, published::add);

        // When
        var step = ((CorrectResult<IterationStep<StatementNode>>) iterator.next()).value();

        // Then
        assertSame(initial, iterator.environment());
        assertEquals(1, published.size());
        assertSame(published.get(0), ((SemanticIterator) step.next()).environment());
    }

    @Test
    @DisplayName(
            "Given: an upstream that fails | When: pulling from the semantic iterator | Then: the"
                    + " error is propagated untouched")
    void semantic_whenUpstreamFails_thenPropagatesError() {
        // Given
        SemanticIterator iterator =
                new SemanticIterator(
                        new SyntacticIterator(
                                okThenBad(), new StubFailingParser<>("Syntactic error: x")),
                        checkerRejecting("none", "unused"),
                        new SemanticEnvironment());

        // When
        String error = drain(iterator).error();

        // Then
        assertEquals("Syntactic error: x [in statement starting at line 1, column 1]", error);
    }
}
