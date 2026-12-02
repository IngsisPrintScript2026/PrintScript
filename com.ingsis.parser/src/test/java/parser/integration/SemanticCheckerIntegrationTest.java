/*
 * My Project
 */

package parser.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import node.AssignNode;
import node.BooleanLiteralNode;
import node.CallFunctionNode;
import node.DeclarationKeywordNode;
import node.IdentifierNode;
import node.IfKeywordNode;
import node.NilExpressionNode;
import node.NumberLiteralNode;
import node.ProgramNode;
import node.StringLiteralNode;
import node.expression.literal.DataType;
import node.keyword.declaration.DeclarationType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import position.SourceRange;
import result.CorrectResult;
import result.Result;
import semantic.SemanticChecker;
import semantic.SemanticStep;
import semantic.environment.SemanticEnvironment;

class SemanticCheckerIntegrationTest {

    @Test
    @DisplayName(
            "Given: SemanticChecker | When: validating declarations, assignments, and scoping |"
                    + " Then: catches semantic errors and verifies valid operations")
    void
            semanticChecker_whenValidatingDeclarationsAndAssignments_thenCatchesErrorsAndPassesValid() {
        SemanticChecker checker = new SemanticChecker();

        DeclarationKeywordNode letDecl =
                new DeclarationKeywordNode(
                        DeclarationType.LET,
                        new IdentifierNode("x", SourceRange.at(1, 1)),
                        new NumberLiteralNode(BigDecimal.TEN, SourceRange.at(1, 1)),
                        DataType.NUMBER,
                        SourceRange.at(1, 1));

        Result<SemanticEnvironment> res1 = checker.checkNode(letDecl, new SemanticEnvironment());

        assertTrue(res1.isCorrect());
        SemanticEnvironment env1 = ((CorrectResult<SemanticEnvironment>) res1).value();

        Result<SemanticEnvironment> reDeclRes = checker.checkNode(letDecl, env1);

        assertFalse(reDeclRes.isCorrect());

        DeclarationKeywordNode badTypeDecl =
                new DeclarationKeywordNode(
                        DeclarationType.LET,
                        new IdentifierNode("y", SourceRange.at(1, 1)),
                        new StringLiteralNode("text", SourceRange.at(1, 1)),
                        DataType.NUMBER,
                        SourceRange.at(1, 1));
        Result<SemanticEnvironment> badTypeRes = checker.checkNode(badTypeDecl, env1);

        assertFalse(badTypeRes.isCorrect());

        DeclarationKeywordNode uninitDecl =
                new DeclarationKeywordNode(
                        DeclarationType.LET,
                        new IdentifierNode("z", SourceRange.at(1, 1)),
                        new NilExpressionNode(),
                        DataType.NUMBER,
                        SourceRange.at(1, 1));
        Result<SemanticEnvironment> uninitRes = checker.checkNode(uninitDecl, env1);

        assertTrue(uninitRes.isCorrect());
        SemanticEnvironment env2 = ((CorrectResult<SemanticEnvironment>) uninitRes).value();

        AssignNode validAssign =
                new AssignNode(
                        new IdentifierNode("x", SourceRange.at(1, 1)),
                        new NumberLiteralNode(BigDecimal.valueOf(99), SourceRange.at(1, 1)),
                        SourceRange.at(1, 1));
        Result<SemanticEnvironment> validAssignRes = checker.checkNode(validAssign, env2);

        assertTrue(validAssignRes.isCorrect());

        AssignNode undeclAssign =
                new AssignNode(
                        new IdentifierNode("unknown", SourceRange.at(1, 1)),
                        new NumberLiteralNode(BigDecimal.valueOf(99), SourceRange.at(1, 1)),
                        SourceRange.at(1, 1));
        Result<SemanticEnvironment> undeclRes = checker.checkNode(undeclAssign, env2);

        assertFalse(undeclRes.isCorrect());

        DeclarationKeywordNode constDecl =
                new DeclarationKeywordNode(
                        DeclarationType.CONST,
                        new IdentifierNode("PI", SourceRange.at(1, 1)),
                        new NumberLiteralNode(BigDecimal.valueOf(3.14), SourceRange.at(1, 1)),
                        DataType.NUMBER,
                        SourceRange.at(1, 1));
        SemanticEnvironment envWithConst =
                ((CorrectResult<SemanticEnvironment>)
                                checker.checkNode(constDecl, new SemanticEnvironment()))
                        .value();
        AssignNode reassignConst =
                new AssignNode(
                        new IdentifierNode("PI", SourceRange.at(1, 1)),
                        new NumberLiteralNode(BigDecimal.valueOf(3.1415), SourceRange.at(1, 1)),
                        SourceRange.at(1, 1));
        Result<SemanticEnvironment> reassignRes = checker.checkNode(reassignConst, envWithConst);

        assertFalse(reassignRes.isCorrect());
    }

    @Test
    @DisplayName(
            "Given: SemanticChecker | When: validating if statements, function calls, and programs"
                    + " | Then: validates conditions and expressions")
    void semanticChecker_whenValidatingIfAndFunctionCalls_thenValidatesConditionsAndExpressions() {
        SemanticChecker checker = new SemanticChecker();

        IfKeywordNode ifNode =
                new IfKeywordNode(
                        new BooleanLiteralNode(true, SourceRange.at(1, 1)),
                        List.of(
                                new DeclarationKeywordNode(
                                        DeclarationType.LET,
                                        new IdentifierNode("inner", SourceRange.at(1, 1)),
                                        new NumberLiteralNode(BigDecimal.ONE, SourceRange.at(1, 1)),
                                        DataType.NUMBER,
                                        SourceRange.at(1, 1))),
                        List.of(),
                        SourceRange.at(1, 1));
        Result<SemanticEnvironment> ifRes = checker.checkNode(ifNode, new SemanticEnvironment());

        assertTrue(ifRes.isCorrect());

        IfKeywordNode badIf =
                new IfKeywordNode(
                        new NumberLiteralNode(BigDecimal.ONE, SourceRange.at(1, 1)),
                        List.of(),
                        List.of(),
                        SourceRange.at(1, 1));
        Result<SemanticEnvironment> badIfRes = checker.checkNode(badIf, new SemanticEnvironment());

        assertFalse(badIfRes.isCorrect());

        CallFunctionNode call =
                new CallFunctionNode(
                        new IdentifierNode("println", SourceRange.at(1, 1)),
                        List.of(new StringLiteralNode("hi", SourceRange.at(1, 1))),
                        SourceRange.at(1, 1));
        Result<SemanticEnvironment> callRes = checker.checkNode(call, new SemanticEnvironment());

        assertTrue(callRes.isCorrect());

        CallFunctionNode badCall =
                new CallFunctionNode(
                        new IdentifierNode("println", SourceRange.at(1, 1)),
                        List.of(new IdentifierNode("unresolved", SourceRange.at(1, 1))),
                        SourceRange.at(1, 1));
        Result<SemanticEnvironment> badCallRes =
                checker.checkNode(badCall, new SemanticEnvironment());

        assertFalse(badCallRes.isCorrect());

        ProgramNode program = new ProgramNode(List.of(call, ifNode), SourceRange.at(1, 1));
        Result<SemanticEnvironment> progRes = checker.check(program);

        assertTrue(progRes.isCorrect());

        SemanticStep step = new SemanticStep(call, new SemanticEnvironment(), null);
        assertEquals(call, step.node());
        assertNotNull(step.updatedEnv());
        assertNull(step.nextStream());
    }
}
