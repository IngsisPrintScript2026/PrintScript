/*
 * My Project
 */

package node;

public sealed interface StatementNode extends Node
        permits DeclarationKeywordNode,
                AssignNode,
                IfKeywordNode,
                WhileKeywordNode,
                ExpressionNode {}
