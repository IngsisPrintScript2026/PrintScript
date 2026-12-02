/*
 * My Project
 */

package node.factory;

import java.util.List;
import node.AssignNode;
import node.BooleanLiteralNode;
import node.CallFunctionNode;
import node.DeclarationKeywordNode;
import node.ExpressionNode;
import node.IdentifierNode;
import node.IfKeywordNode;
import node.NilExpressionNode;
import node.NumberLiteralNode;
import node.OperatorNode;
import node.ProgramNode;
import node.StatementNode;
import node.StringLiteralNode;
import node.WhileKeywordNode;
import node.expression.operator.OperatorType;
import node.keyword.declaration.DeclarationInfo;
import position.Position;
import position.SourceRange;
import token.Token;

public final class NodeFactory {
    private static final SourceRange PROGRAM_START = SourceRange.at(new Position(1, 1));

    private NodeFactory() {}

    public static IdentifierNode createIdentifier(Token token) {
        return new IdentifierNode(token.value(), token.range());
    }

    public static DeclarationKeywordNode createDeclaration(
            DeclarationInfo info, IdentifierNode id, ExpressionNode expr, Token semicolon) {
        return new DeclarationKeywordNode(
                info.type(),
                id,
                expr,
                info.declaredType(),
                SourceRange.covering(info.keyword().range(), semicolon.range()));
    }

    public static AssignNode createAssign(IdentifierNode id, ExpressionNode expr, Token semicolon) {
        return new AssignNode(id, expr, SourceRange.covering(id.range(), semicolon.range()));
    }

    // Una expresión usada como sentencia ("println(x);") cubre también su ';', igual que una
    // declaración o una asignación: así los errores semánticos y de runtime marcan la sentencia.
    public static ExpressionNode createExpressionStatement(ExpressionNode expr, Token semicolon) {
        SourceRange range = SourceRange.covering(expr.range(), semicolon.range());
        return switch (expr) {
            case CallFunctionNode call ->
                    new CallFunctionNode(call.identifierNode(), call.argumentNodes(), range);
            case OperatorNode op ->
                    new OperatorNode(op.operatorType(), op.left(), op.right(), range);
            case IdentifierNode id -> new IdentifierNode(id.name(), range);
            case NumberLiteralNode number -> new NumberLiteralNode(number.rawValue(), range);
            case StringLiteralNode string -> new StringLiteralNode(string.rawValue(), range);
            case BooleanLiteralNode bool -> new BooleanLiteralNode(bool.rawValue(), range);
            case NilExpressionNode nil -> nil;
        };
    }

    public static CallFunctionNode createCall(
            IdentifierNode id, List<ExpressionNode> args, SourceRange range) {
        return new CallFunctionNode(id, args, range);
    }

    public static IfKeywordNode createIf(
            ExpressionNode cond,
            List<StatementNode> thenBody,
            List<StatementNode> elseBody,
            SourceRange range) {
        return new IfKeywordNode(cond, thenBody, elseBody, range);
    }

    public static OperatorNode createOperator(
            OperatorType type, ExpressionNode left, ExpressionNode right) {
        return new OperatorNode(
                type, left, right, SourceRange.covering(left.range(), right.range()));
    }

    public static ProgramNode createProgram(List<StatementNode> statements) {
        if (statements.isEmpty()) {
            return new ProgramNode(statements, PROGRAM_START);
        }
        SourceRange range =
                SourceRange.covering(
                        statements.get(0).range(), statements.get(statements.size() - 1).range());
        return new ProgramNode(statements, range);
    }

    public static WhileKeywordNode createWhile(
            ExpressionNode cond, List<StatementNode> body, SourceRange range) {
        return new WhileKeywordNode(cond, body, range);
    }
}
