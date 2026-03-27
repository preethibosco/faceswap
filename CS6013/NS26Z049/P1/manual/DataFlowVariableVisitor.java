import syntaxtree.*;
import visitor.GJDepthFirst;
import java.util.Enumeration;

public class DataFlowVariableVisitor extends GJDepthFirst<DataFlowState, DataFlowState> {

    // =========================================================================
    // Default GJDepthFirst feeds class fields into visit(SimpleVarDeclaration),
    // which is meant for LOCAL variables only. Class fields are implicitly
    // initialized and must not be tracked in the data-flow state.
    // We skip the field list and manually reach each MethodDeclaration.
    // =========================================================================

    @Override
    public DataFlowState visit(ClassDeclaration n, DataFlowState inState) {
        // f3 = (SimpleVarDeclaration)* -- skip, class fields are not locals
        // f4 = (MethodDeclaration)* -- visit each method; each creates its own scope
        for (Enumeration<Node> e = n.f4.elements(); e.hasMoreElements();) {
            e.nextElement().accept(this, inState);
        }
        return inState;
    }

    @Override
    public DataFlowState visit(ClassExtendsDeclaration n, DataFlowState inState) {
        // f5 = (SimpleVarDeclaration)* -- skip, class fields are not locals
        // f6 = (MethodDeclaration)* -- visit each method
        for (Enumeration<Node> e = n.f6.elements(); e.hasMoreElements();) {
            e.nextElement().accept(this, inState);
        }
        return inState;
    }

    // =========================================================================
    // GJDepthFirst.visit(Statement) and visit(VarDeclaration) both call
    // n.f0.accept() but discard the return value (_ret stays null).
    // Any caller chaining state through these nodes gets null back -> NPE.
    //fixing this.
    // =========================================================================

    @Override
    public DataFlowState visit(Statement n, DataFlowState inState) {
        // n.f0 is a NodeChoice; dispatch to the concrete statement and return its result.
        return (DataFlowState) n.f0.accept(this, inState);
    }

    @Override
    public DataFlowState visit(VarDeclaration n, DataFlowState inState) {
        // n.f0 is a NodeChoice; dispatch to SimpleVarDeclaration or FinalVarDeclaration.
        return (DataFlowState) n.f0.accept(this, inState);
    }

    // =========================================================================
    // Default GJDepthFirst.visit(Block) visits f1 (Statement*) via
    // visit(NodeListOptional), which visits each child with the SAME argu and
    // returns null. Statements inside a block never see each other's state.
    // fixing block state chaining
    // =========================================================================

    @Override
    public DataFlowState visit(Block n, DataFlowState inState) {
        // f1 = (Statement)* -- manually chain state so each statement feeds the next.
        DataFlowState state = inState;
        for (Enumeration<Node> e = n.f1.elements(); e.hasMoreElements();) {
            state = (DataFlowState) e.nextElement().accept(this, state);
        }
        return state;
    }

    // =========================================================================
    // PHASE 1 -- METHOD SETUP & DECLARATIONS
    // =========================================================================

    @Override
    public DataFlowState visit(MethodDeclaration n, DataFlowState inState) {
        // Fresh scope -- locals never leak across methods in burito java.
        DataFlowState methodState = DataFlowState.createEmpty();

        //  NodeOptional.accept() returns null when absent (no parameters).
        // Guard so methodState stays as createEmpty() for zero-param methods.
        if (n.f4.present()) {
            methodState = (DataFlowState) n.f4.accept(this, methodState);
        }

        // NodeListOptional.accept() always returns null (visit() discards
        // each child's result). Iterate f7 and f8 manually to chain state.
        // f7 = (VarDeclaration)*
        for (Enumeration<Node> e = n.f7.elements(); e.hasMoreElements();) {
            methodState = (DataFlowState) e.nextElement().accept(this, methodState);
        }

        // f8 = (Statement)*
        for (Enumeration<Node> e = n.f8.elements(); e.hasMoreElements();) {
            methodState = (DataFlowState) e.nextElement().accept(this, methodState);
        }

        // f10 = return Expression -- validate any identifiers used.
        // Expressions do not mutate state; call for side-effect validation only.
        n.f10.accept(this, methodState);

        return methodState;
    }

    @Override
    public DataFlowState visit(FormalParameterList n, DataFlowState inState) {
        // f0 = FormalParameter() -- first (or only) parameter
        DataFlowState state = (DataFlowState) n.f0.accept(this, inState);
        // f1 = ( FormalParameterRest() )* -- each additional ", Type name"
        for (Enumeration<Node> e = n.f1.elements(); e.hasMoreElements();) {
            state = (DataFlowState) e.nextElement().accept(this, state);
        }
        return state;
    }

    @Override
    public DataFlowState visit(FormalParameterRest n, DataFlowState inState) {
        // f0 = "," -- skip
        // f1 = FormalParameter()
        return (DataFlowState) n.f1.accept(this, inState);
    }

    @Override
    public DataFlowState visit(FormalParameter n, DataFlowState inState) {
        // Parameters are always initialized by the caller.
        String paramName = n.f1.f0.tokenImage;
        return inState.generateOutState(paramName, false);
    }

    @Override
    public DataFlowState visit(SimpleVarDeclaration n, DataFlowState inState) {
        // Declare the variable but do NOT mark it initialized yet.
        String varName = n.f1.f0.tokenImage;
        return inState.withDeclared(varName);
    }

    @Override
    public DataFlowState visit(FinalVarDeclaration n, DataFlowState inState) {
        String varName = n.f2.f0.tokenImage;
        // FIX 6 -- RHS (f4) is an Expression: visit for validation only.
        // Default expression visitors return null; never capture that return.
        n.f4.accept(this, inState);
        return inState.generateOutState(varName, true);
    }

    // =========================================================================
    // PHASE 2 -- WRITE OPERATIONS
    // =========================================================================

    @Override
    public DataFlowState visit(AssignmentStatement n, DataFlowState inState) {
        String targetVar = n.f0.f0.tokenImage;

        // Check for illegal write to a final variable.
        if (inState.isFinal(targetVar)) {
            System.out.println("Final variable being assigned.");
            System.exit(0);
        }

        //  RHS (f2) is an Expression: validate only, do not capture return.
        n.f2.accept(this, inState);

        // OUT = IN union {targetVar}
        return inState.generateOutState(targetVar, false);
    }

    @Override
    public DataFlowState visit(FieldAssignmentStatement n, DataFlowState inState) {
        // f0 = Expression() -- validate the object reference (e.g. 'this')
        n.f0.accept(this, inState);
        // f4 = Expression() -- validate RHS for uninitialized locals
        n.f4.accept(this, inState);
        // Field writes never change local variable initialization state.
        return inState;
    }

    @Override
    public DataFlowState visit(PrintStatement n, DataFlowState inState) {
        // f2 = Expression() -- validate for uninitialized locals
        n.f2.accept(this, inState);
        // Printing never changes local variable initialization state.
        return inState;
    }

    @Override
    public DataFlowState visit(ArrayAssignmentStatement n, DataFlowState inState) {
        String arrayVar = n.f0.f0.tokenImage;

        // The array reference must be initialized before we can index into it.
        if (inState.isDeclared(arrayVar) && !inState.isInitialized(arrayVar)) {
            System.out.println("Uninitialized variable found.");
            System.exit(0);
        }

        //  index (f2) and value (f5) are Expressions: validate only.
        n.f2.accept(this, inState);
        n.f5.accept(this, inState);

        // Heap mutation does not change which variables are initialized.
        return inState;
    }

    // =========================================================================
    // PHASE 3 -- CONTROL FLOW
    // =========================================================================

    @Override
    public DataFlowState visit(IfStatement n, DataFlowState inState) {
        // condition (f2) is an Expression: validate only.
        n.f2.accept(this, inState);

        // f4 / f6 are Statements -- with visit(Statement) and visit(Block) fixed,
        // these correctly return the updated DataFlowState from each branch.
        DataFlowState outIf   = (DataFlowState) n.f4.accept(this, inState);
        DataFlowState outElse = (DataFlowState) n.f6.accept(this, inState);

        // Null guard: fall back to inState if a branch returned null.
        if (outIf   == null) outIf   = inState;
        if (outElse == null) outElse = inState;

        // OUT = OUT_IF intersect OUT_ELSE  (must-reach initialization)
        return outIf.intersect(outElse);
    }

    @Override
    public DataFlowState visit(WhileStatement n, DataFlowState inState) {
        // condition (f2) is an Expression: validate only.
        n.f2.accept(this, inState);

        // Body (f4): visit to detect errors inside; body initializations are
        // not guaranteed to execute so the result is intentionally discarded.
        n.f4.accept(this, inState);

        // OUT = IN  (conservative: loop body may never run)
        return inState;
    }

    @Override
    public DataFlowState visit(ForStatement n, DataFlowState inState) {
        // --- Init clause: Identifier (f2) = Expression (f4) ---
        String loopVar = n.f2.f0.tokenImage;

        //  init RHS (f4) is an Expression: validate only.
        n.f4.accept(this, inState);

        if (inState.isFinal(loopVar)) {
            System.out.println("Final variable being assigned.");
            System.exit(0);
        }

        // Init assignment leaks into the enclosing scope.
        DataFlowState postInitState = inState.generateOutState(loopVar, false);

        // --- Condition (f6): Expression -- validate only ---
        n.f6.accept(this, postInitState);

        // --- Body (f12): Statement -- visit for error detection ---
        //  body is at f12, NOT f10 (f10 is the update Expression)
        DataFlowState loopBodyState = (DataFlowState) n.f12.accept(this, postInitState);
        if (loopBodyState == null) loopBodyState = postInitState;

        // --- Update clause: Identifier (f8) = Expression (f10) ---
        String updateVar = n.f8.f0.tokenImage;
        if (loopBodyState.isFinal(updateVar)) {
            System.out.println("Final variable being assigned.");
            System.exit(0);
        }
        // -- update RHS (f10) is an Expression: validate only.
        n.f10.accept(this, loopBodyState);

        // OUT = postInitState (body/update may not execute; init clause leaks out)
        return postInitState;
    }

    // =========================================================================
    // PHASE 4 -- READ OPERATIONS (VALIDATION)
    // =========================================================================

    @Override
    public DataFlowState visit(Identifier n, DataFlowState inState) {
        String varName = n.f0.tokenImage;
        // Declared locally but not initialized on all reaching paths -> error.
        // Not in registry at all -> class field (implicitly initialized) -> no error.
        if (inState.isDeclared(varName) && !inState.isInitialized(varName)) {
            System.out.println("Uninitialized variable found.");
            System.exit(0);
        }
        return inState;
    }

    // Pass state through all tokens (operators, keywords, literals).
    @Override
    public DataFlowState visit(NodeToken n, DataFlowState inState) {
        return inState;
    }
}