/*
 * My Project
 */

package common.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import node.AssignNode;
import node.BooleanLiteralNode;
import node.CallFunctionNode;
import node.DeclarationKeywordNode;
import node.IdentifierNode;
import node.IfKeywordNode;
import node.NilExpressionNode;
import node.NumberLiteralNode;
import node.OperatorNode;
import node.ProgramNode;
import node.StringLiteralNode;
import node.WhileKeywordNode;
import node.expression.literal.DataType;
import node.expression.operator.OperatorType;
import node.factory.NodeFactory;
import node.keyword.declaration.DeclarationType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import position.Position;
import position.SourceRange;
import result.CorrectResult;
import result.Result;
import token.Token;
import token.TokenType;

class NodeFactoryUnitTest {

    @Test
    @DisplayName(
            "Given: NodeFactory | When: creating AST nodes | Then: properties and hierarchies match"
                    + " expectations")
    void nodeFactory_whenCreatingNodes_thenPropertiesAndHierarchiesMatchExpectations() {
        // Given: tokens for AST node creation
        Token idTok = new Token(TokenType.IDENTIFIER, "x", new Position(1, 1));
        Token numTok = new Token(TokenType.NUMBER_LITERAL, "42", new Position(1, 5));
        Token letTok = new Token(TokenType.LET, "let", new Position(1, 1));
        Token semiTok = new Token(TokenType.SEMICOLON, ";", new Position(1, 7));
        SourceRange ifRange = new SourceRange(new Position(2, 1), new Position(2, 20));
        SourceRange whileRange = new SourceRange(new Position(3, 1), new Position(5, 1));
        SourceRange callRange = new SourceRange(new Position(1, 1), new Position(1, 12));

        // When: creating nodes through NodeFactory and direct constructors
        IdentifierNode idNode = NodeFactory.createIdentifier(idTok);
        NumberLiteralNode numNode =
                new NumberLiteralNode(new BigDecimal("42"), SourceRange.at(1, 5));
        StringLiteralNode strNode = new StringLiteralNode("hello", SourceRange.at(1, 1));
        BooleanLiteralNode boolNode = new BooleanLiteralNode(true, SourceRange.at(1, 1));
        NilExpressionNode nilNode = new NilExpressionNode();

        DeclarationKeywordNode decl1 =
                NodeFactory.createDeclaration(
                        new node.keyword.declaration.DeclarationInfo(
                                DeclarationType.LET, DataType.NUMBER, letTok),
                        idNode,
                        numNode,
                        semiTok);
        DeclarationKeywordNode decl2 =
                NodeFactory.createDeclaration(
                        new node.keyword.declaration.DeclarationInfo(
                                DeclarationType.CONST, null, letTok),
                        idNode,
                        numNode,
                        semiTok);
        AssignNode assign = NodeFactory.createAssign(idNode, numNode, semiTok);
        IdentifierNode printlnId =
                NodeFactory.createIdentifier(
                        new Token(TokenType.IDENTIFIER, "println", new Position(1, 1)));
        CallFunctionNode call =
                NodeFactory.createCall(printlnId, List.of(idNode, numNode), callRange);
        IfKeywordNode ifNode =
                NodeFactory.createIf(boolNode, List.of(decl1), List.of(assign), ifRange);
        WhileKeywordNode whileNode = NodeFactory.createWhile(boolNode, List.of(decl1), whileRange);
        OperatorNode opNode = NodeFactory.createOperator(OperatorType.PLUS, numNode, numNode);
        ProgramNode prog = NodeFactory.createProgram(List.of(decl1, assign, ifNode));

        // Then: all nodes preserve expected symbols, children, and properties
        assertEquals("x", idNode.name());
        assertEquals(1, idNode.line());
        assertEquals(1, idNode.column());
        assertEquals("x", idNode.symbol());
        assertTrue(idNode.children().isEmpty());

        assertEquals(new BigDecimal("42"), numNode.rawValue());
        assertEquals(new BigDecimal("42"), ((CorrectResult<BigDecimal>) numNode.value()).value());
        assertEquals(1, numNode.line());
        assertEquals(5, numNode.column());
        assertEquals("42", numNode.symbol());
        assertTrue(numNode.children().isEmpty());

        assertEquals("hello", strNode.rawValue());
        assertEquals("hello", ((CorrectResult<String>) strNode.value()).value());
        assertEquals(1, strNode.line());
        assertEquals(1, strNode.column());
        assertEquals("hello", strNode.symbol());
        assertTrue(strNode.children().isEmpty());

        assertEquals(true, boolNode.rawValue());
        assertEquals(true, ((CorrectResult<Boolean>) boolNode.value()).value());
        assertEquals(1, boolNode.line());
        assertEquals(1, boolNode.column());
        assertEquals("true", boolNode.symbol());
        assertTrue(boolNode.children().isEmpty());

        assertEquals("NIL", nilNode.symbol());
        assertEquals(-1, nilNode.line());
        assertEquals(-1, nilNode.column());
        assertTrue(nilNode.children().isEmpty());

        assertEquals(DeclarationType.LET, decl1.declarationType());
        assertEquals(DataType.NUMBER, decl1.dataType());
        assertEquals(DataType.NUMBER, decl1.declaredType());
        assertEquals(idNode, decl1.identifierNode());
        assertEquals(numNode, decl1.expressionNode());
        assertEquals(1, decl1.line());
        assertEquals(1, decl1.column());
        assertEquals("let", decl1.symbol());
        assertTrue(decl1.isMutable());
        assertEquals(2, decl1.children().size());

        assertEquals(DeclarationType.CONST, decl2.declarationType());
        assertFalse(decl2.isMutable());
        assertNull(decl2.dataType());
        assertNull(decl2.declaredType());

        assertEquals("=", assign.symbol());
        assertEquals(idNode, assign.identifierNode());
        assertEquals(numNode, assign.expressionNode());
        assertEquals(1, assign.line());
        assertEquals(1, assign.column());
        assertEquals(new SourceRange(new Position(1, 1), new Position(1, 7)), assign.range());
        assertEquals(2, assign.children().size());

        assertEquals("println", call.symbol());
        assertEquals("println", call.identifierNode().name());
        assertEquals(2, call.argumentNodes().size());
        assertEquals(callRange, call.range());
        assertEquals(3, call.children().size());

        assertEquals("if", ifNode.symbol());
        assertEquals(boolNode, ifNode.condition());
        assertEquals(1, ifNode.thenBody().size());
        assertEquals(1, ifNode.elseBody().size());
        assertEquals(ifRange, ifNode.range());
        assertEquals(3, ifNode.children().size());

        assertEquals("while", whileNode.symbol());
        assertEquals(boolNode, whileNode.condition());
        assertEquals(1, whileNode.body().size());
        assertEquals(whileRange, whileNode.range());
        assertEquals(2, whileNode.children().size());

        assertEquals("+", opNode.symbol());
        assertEquals(OperatorType.PLUS, opNode.operatorType());
        assertEquals(numNode, opNode.left());
        assertEquals(numNode, opNode.right());
        assertEquals(1, opNode.line());
        assertEquals(5, opNode.column());
        assertEquals(2, opNode.children().size());

        assertEquals("PROGRAM", prog.symbol());
        assertEquals(3, prog.statements().size());
        assertEquals(3, prog.children().size());
        assertEquals(1, prog.line());
        assertEquals(1, prog.column());
        assertEquals(ifRange.end(), prog.range().end());
    }

    @Test
    @DisplayName(
            "Given: DataType, DeclarationType, OperatorType | When: querying enums | Then:"
                    + " conversions and predicates succeed")
    void enums_whenQueried_thenConversionsAndPredicatesSucceed() {
        // Given: tokens and strings for DataType, DeclarationType, OperatorType
        Token boolTok = new Token(TokenType.BOOLEAN, "boolean", new Position(1, 1));
        Token letTok = new Token(TokenType.LET, "let", new Position(1, 1));

        // When & Then: verify DataType queries
        assertTrue(DataType.exists(boolTok));
        assertTrue(DataType.exists(TokenType.STRING));
        assertFalse(DataType.exists((Token) null));
        assertFalse(DataType.exists((TokenType) null));
        assertEquals(Optional.of(DataType.NUMBER), DataType.fromTokenType(TokenType.NUMBER));
        assertEquals(Optional.empty(), DataType.fromTokenType(TokenType.IDENTIFIER));
        assertEquals(Optional.of(DataType.STRING), DataType.fromKeyword("STRING"));
        assertEquals(Optional.empty(), DataType.fromKeyword("UNKNOWN"));
        assertEquals(Optional.empty(), DataType.fromKeyword(null));

        // When & Then: verify DeclarationType queries
        assertTrue(DeclarationType.exists(letTok));
        assertTrue(DeclarationType.exists(TokenType.CONST));
        assertFalse(DeclarationType.exists((Token) null));
        assertFalse(DeclarationType.exists((TokenType) null));
        assertEquals(
                Optional.of(DeclarationType.LET), DeclarationType.fromTokenType(TokenType.LET));
        assertEquals(
                Optional.of(DeclarationType.CONST), DeclarationType.fromTokenType(TokenType.CONST));
        assertEquals(Optional.empty(), DeclarationType.fromTokenType(TokenType.IDENTIFIER));
        assertEquals(Optional.of(DeclarationType.LET), DeclarationType.fromKeyword("LET"));
        assertEquals(Optional.empty(), DeclarationType.fromKeyword(null));

        // When & Then: verify OperatorType queries
        assertTrue(OperatorType.isOperator("+"));
        assertTrue(OperatorType.isOperator("-"));
        assertTrue(OperatorType.isOperator("*"));
        assertTrue(OperatorType.isOperator("/"));
        assertTrue(OperatorType.isOperator("="));
        assertFalse(OperatorType.isOperator("?"));

        assertEquals(2, OperatorType.ASSIGNATION.lBindingPower());
        assertEquals(1, OperatorType.ASSIGNATION.rBindingPower());
        assertEquals("+", OperatorType.PLUS.symbol());

        Result<OperatorType> opRes = OperatorType.fromSymbol("+");
        assertTrue(opRes.isCorrect());
        Result<OperatorType> badRes = OperatorType.fromSymbol("invalid");
        assertFalse(badRes.isCorrect());
    }
}
