package ast.stmt;

import ast.ASTNode;

public class DebuggerStatement extends ASTNode {

    @Override
    public String prettyPrint(String indent) {
        return "DebuggerStatement";
    }
}
