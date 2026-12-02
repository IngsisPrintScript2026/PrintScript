/*
 * My Project
 */

package interpreter;

import environment.Environment;
import iterator.SafeIterator;
import node.ProgramNode;
import node.StatementNode;
import result.Result;

public interface Interpreter {
    Result<Void> interpret(SafeIterator<StatementNode> statements, Environment runtimeEnv);

    Result<Void> interpret(ProgramNode program);

    Result<Void> interpret(ProgramNode program, Environment globalEnv);
}
