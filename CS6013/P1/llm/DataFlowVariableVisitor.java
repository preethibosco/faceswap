import syntaxtree.*;
import visitor.GJDepthFirst;
import java.util.Enumeration;

/**
 * Data-Flow Variable Visitor for BuritoJava.
 *
 * Performs two semantic checks via Reaching-Definitions analysis over the
 * JTB-generated Abstract Syntax Tree:
 *
 *   (1) Final variable reassignment  -->  "Final variable being assigned."
 *   (2) Uninitialized variable read  -->  "Uninitialized variable found."
 *
 * --- Analysis design -------------------------------------------------------
 * Implements GJDepthFirst<DataFlowState, DataFlowState>:
 *   argu (second parameter) = IN state arriving at this node.
 *   return value            = OUT state leaving this node.
 *
 * Data-flow transfer function:
 *   OUT[B] = GEN[B] union (IN[B] - KILL[B])
 *   GEN[x = e]  = {x}    (one new definition is generated)
 *   KILL[x = e] = {}     (irrelevant for this analysis)
 *   JOIN        = intersect (must-reach: initialized on ALL paths)
 *
 * --- Scope rules -----------------------------------------------------------
 * Each method creates a fresh DataFlowState (method-local scope only).
 * Class fields are NEVER entered into the registry: reads of class fields
 * have isDeclared() = false and are silently allowed (implicitly initialized).
 * A local variable that shadows a class field overrides the field: once
 * withDeclared() is called, the name maps to the new local index, and reads
 * are checked against the local's initialization status.
 *
 * --- Override rationale ----------------------------------------------------
 * GJDepthFirst's default visit(X, argu) fans out to all children with the same
 * argu and returns null.  This breaks state-chaining for sequential statements.
 * We override every node that (a) sequences sub-nodes or (b) branches/loops.
 */
public class DataFlowVariableVisitor extends GJDepthFirst<DataFlowState, DataFlowState> {

    // =========================================================================
    // CLASS-LEVEL WRAPPERS
    // Skip class fields (implicitly initialized, not local variables).
    // Each method is analyzed in isolation with a fresh scope.
    // =========================================================================

    /**
     * ClassDeclaration:
     *   f3 = (SimpleVarDeclaration)* -- CLASS FIELDS: skip
     *   f4 = (MethodDeclaration)*    -- analyze each method
     */
    @Override
    public DataFlowState visit(ClassDeclaration n, DataFlowState inState) {
        for (Enumeration<Node> e = n.f4.elements(); e.hasMoreElements();)
            e.nextElement().accept(this, inState);
        return inState;
    }

    /**
     * ClassExtendsDeclaration:
     *   f5 = (SimpleVarDeclaration)* -- CLASS FIELDS: skip
     *   f6 = (MethodDeclaration)*    -- analyze each method
     */
    @Override
    public DataFlowState visit(ClassExtendsDeclaration n, DataFlowState inState) {
        for (Enumeration<Node> e = n.f6.elements(); e.hasMoreElements();)
            e.nextElement().accept(this, inState);
        return inState;
    }

    // =========================================================================
    // FIXUPS FOR NODES WHOSE DEFAULT VISITS DISCARD RETURN VALUES
    // GJDepthFirst.visit(NodeChoice/NodeListOptional) always returns null.
    // Any caller that chains state through these nodes would receive null (NPE).
    // =========================================================================

    /**
     * Statement wraps a NodeChoice.  Dispatch to the concrete statement and
     * return its result so the enclosing sequence can chain state forward.
     */
    @Override
    public DataFlowState visit(Statement n, DataFlowState inState) {
        return (DataFlowState) n.f0.accept(this, inState);
    }

    /**
     * VarDeclaration is a NodeChoice between SimpleVarDeclaration and
     * FinalVarDeclaration.  Both return an updated state.
     */
    @Override
    public DataFlowState visit(VarDeclaration n, DataFlowState inState) {
        return (DataFlowState) n.f0.accept(this, inState);
    }

    /**
     * Block: "{" Statement* "}"
     * The default visitor passes the SAME argu to every statement and discards
     * their results.  We chain state sequentially so earlier assignments are
     * visible to later reads inside the same block.
     */
    @Override
    public DataFlowState visit(Block n, DataFlowState inState) {
        DataFlowState state = inState;
        for (Enumeration<Node> e = n.f1.elements(); e.hasMoreElements();)
            state = (DataFlowState) e.nextElement().accept(this, state);
        return state;
    }

    // =========================================================================
    // PHASE 1 -- METHOD SETUP & DECLARATIONS
    // =========================================================================

    /**
     * MethodDeclaration:
     *   f4  = ( FormalParameterList() )?  -- parameters: always initialized
     *   f7  = ( VarDeclaration() )*       -- local declarations
     *   f8  = ( Statement() )*            -- method body
     *   f10 = return Expression()         -- return expression
     *
     * Each method gets a fresh scope.  All state-chaining is done manually
     * because NodeListOptional's default visitor discards return values.
     */
    @Override
    public DataFlowState visit(MethodDeclaration n, DataFlowState inState) {
        // Fresh scope: locals never escape method boundaries in BuritoJava.
        DataFlowState s = DataFlowState.createEmpty();

        // Formal parameters (always initialized by the caller).
        if (n.f4.present())
            s = (DataFlowState) n.f4.accept(this, s);

        // Variable declarations (SimpleVarDeclaration or FinalVarDeclaration).
        for (Enumeration<Node> e = n.f7.elements(); e.hasMoreElements();)
            s = (DataFlowState) e.nextElement().accept(this, s);

        // Statements: each sees the OUT state of its predecessor.
        for (Enumeration<Node> e = n.f8.elements(); e.hasMoreElements();)
            s = (DataFlowState) e.nextElement().accept(this, s);

        // Return expression: validate for uninitialized reads (side-effect only).
        n.f10.accept(this, s);

        return s;
    }

    @Override
    public DataFlowState visit(FormalParameterList n, DataFlowState inState) {
        DataFlowState s = (DataFlowState) n.f0.accept(this, inState);
        for (Enumeration<Node> e = n.f1.elements(); e.hasMoreElements();)
            s = (DataFlowState) e.nextElement().accept(this, s);
        return s;
    }

    @Override
    public DataFlowState visit(FormalParameterRest n, DataFlowState inState) {
        // f0 = "," (skip), f1 = FormalParameter()
        return (DataFlowState) n.f1.accept(this, inState);
    }

    /**
     * FormalParameter: Type() Identifier()
     * Parameters are guaranteed initialized at method entry (passed by caller).
     */
    @Override
    public DataFlowState visit(FormalParameter n, DataFlowState inState) {
        String paramName = n.f1.f0.tokenImage;
        return inState.generateOutState(paramName, false);
    }

    /**
     * SimpleVarDeclaration: Type() Identifier() ";"
     * Declare the variable without initializing it.
     * Transfer: OUT = IN with varName added to declaredLocals only.
     */
    @Override
    public DataFlowState visit(SimpleVarDeclaration n, DataFlowState inState) {
        String varName = n.f1.f0.tokenImage;
        return inState.withDeclared(varName);
    }

    /**
     * FinalVarDeclaration: "final" Type() Identifier() "=" Expression() ";"
     * Visit the RHS expression first (may contain uninitialized reads).
     * Then mark the variable as final AND initialized.
     * Transfer: OUT = GEN[varName] union IN  (with final bit set)
     */
    @Override
    public DataFlowState visit(FinalVarDeclaration n, DataFlowState inState) {
        String varName = n.f2.f0.tokenImage;
        // Validate RHS (f4) for uninitialized reads (side-effect only).
        n.f4.accept(this, inState);
        return inState.generateOutState(varName, true);
    }

    // =========================================================================
    // PHASE 2 -- WRITE OPERATIONS (ASSIGNMENT STATEMENTS)
    // =========================================================================

    /**
     * AssignmentStatement: Identifier() "=" Expression() ";"
     *
     * Checks:
     *   (a) Writing to a final variable -> "Final variable being assigned."
     *   (b) Reading uninitialized vars in the RHS expression
     *
     * Transfer: OUT = GEN[targetVar] union IN
     */
    @Override
    public DataFlowState visit(AssignmentStatement n, DataFlowState inState) {
        String targetVar = n.f0.f0.tokenImage;

        // (a) Final-reassignment check.
        if (inState.isFinal(targetVar)) {
            System.out.println("Final variable being assigned.");
            System.exit(0);
        }

        // (b) Validate RHS expression (side-effect; return value ignored).
        n.f2.accept(this, inState);

        // Transfer: OUT = IN union {targetVar}
        return inState.generateOutState(targetVar, false);
    }

    /**
     * ArrayAssignmentStatement: Identifier() "[" Expression() "]" "=" Expression() ";"
     *
     * Checks:
     *   (a) Array variable must be initialized before indexed write.
     *   (b) Index (f2) and value (f5) expressions may contain uninitialized reads.
     *
     * Writing arr[i] mutates the heap; it does NOT re-bind the local variable,
     * so the local-variable initialization state is unchanged.
     * Final arrays: arr[i] = v is legal even when arr is final (heap mutation,
     * not reference rebinding) -- no final check performed here.
     */
    @Override
    public DataFlowState visit(ArrayAssignmentStatement n, DataFlowState inState) {
        String arrayVar = n.f0.f0.tokenImage;

        // (a) Array reference must be initialized.
        if (inState.isDeclared(arrayVar) && !inState.isInitialized(arrayVar)) {
            System.out.println("Uninitialized variable found.");
            System.exit(0);
        }

        // (b) Validate index and value expressions.
        n.f2.accept(this, inState);
        n.f5.accept(this, inState);

        return inState;  // heap mutation leaves local-var state unchanged
    }

    /**
     * FieldAssignmentStatement: Expression() "." Identifier() "=" Expression() ";"
     *
     * Validates the receiver (f0) and RHS (f4) for uninitialized reads.
     * Field writes (this.x = v) never affect local-variable initialization state.
     * The field name f2 is NOT checked: field names are not local variables.
     */
    @Override
    public DataFlowState visit(FieldAssignmentStatement n, DataFlowState inState) {
        n.f0.accept(this, inState);  // receiver expression
        n.f4.accept(this, inState);  // RHS expression
        return inState;
    }

    /**
     * PrintStatement: "System.out.println" "(" Expression() ")" ";"
     * Validate the argument expression for uninitialized reads.
     * Printing does not change local-variable state.
     */
    @Override
    public DataFlowState visit(PrintStatement n, DataFlowState inState) {
        n.f2.accept(this, inState);
        return inState;
    }

    // =========================================================================
    // PHASE 3 -- CONTROL FLOW
    // =========================================================================

    /**
     * IfStatement: "if" "(" Expression() ")" Statement() "else" Statement()
     *
     * Data-flow equations:
     *   OUT_then = visit(f4, IN)
     *   OUT_else = visit(f6, IN)
     *   OUT      = OUT_then INTERSECT OUT_else   (must-reach join)
     *
     * A variable is definitely initialized after the if-else only if it is
     * initialized on BOTH the then-branch AND the else-branch.
     */
    @Override
    public DataFlowState visit(IfStatement n, DataFlowState inState) {
        // Validate condition (side-effect only).
        n.f2.accept(this, inState);

        // Analyze both branches independently from the same IN state.
        DataFlowState outThen = (DataFlowState) n.f4.accept(this, inState);
        DataFlowState outElse = (DataFlowState) n.f6.accept(this, inState);

        // Null guard: fall back to inState if a branch returned null.
        if (outThen == null) outThen = inState;
        if (outElse == null) outElse = inState;

        // Join: OUT = OUT_then INTERSECT OUT_else  (conservative must-reach)
        return outThen.intersect(outElse);
    }

    /**
     * WhileStatement: "while" "(" Expression() ")" Statement()
     *
     * Conservative analysis: the loop body may never execute.
     *
     * Data-flow equations:
     *   OUT_body = visit(f4, IN)  -- analyzed only for error detection inside body
     *   OUT      = IN             -- body initializations are not guaranteed
     *
     * The condition and body are validated for semantic errors, but any
     * initializations that occur only inside the loop are discarded from OUT.
     */
    @Override
    public DataFlowState visit(WhileStatement n, DataFlowState inState) {
        // Validate condition (side-effect only).
        n.f2.accept(this, inState);

        // Analyze body for errors; its initialization effects are NOT exported.
        n.f4.accept(this, inState);

        // OUT = IN  (conservative: loop may execute zero times)
        return inState;
    }

    /**
     * ForStatement:
     *   "for" "(" Identifier(f2) "=" Expression(f4) ";"
     *             Expression(f6) ";"
     *             Identifier(f8) "=" Expression(f10) ")" Statement(f12)
     *
     * Execution order:  init once -> [check cond -> body -> update]* -> exit
     *
     * The INIT clause (f2 = f4) executes exactly ONCE before the first condition
     * check, so the init variable IS definitely initialized after the for loop.
     *
     * The BODY (f12) and UPDATE (f8 = f10) execute only when cond is true:
     *   - Assignments inside the body do NOT flow out as definite initializations.
     *   - The update-target variable (f8) is NOT guaranteed initialized after loop.
     *
     * Data-flow equations:
     *   postInitState = IN union {initVar}
     *   OUT_body      = visit(f12, postInitState)   -- error detection only
     *   OUT           = postInitState               -- only init is guaranteed
     *
     * Checks:
     *   (a) Init target (f2) must not be final.
     *   (b) Update target (f8) must not be final.
     *   (c) Uninitialized reads in f4, f6, f10, or f12 are flagged.
     */
    @Override
    public DataFlowState visit(ForStatement n, DataFlowState inState) {
        String initVar   = n.f2.f0.tokenImage;
        String updateVar = n.f8.f0.tokenImage;

        // (a) Validate init RHS (f4), then check for final violation on init target.
        n.f4.accept(this, inState);
        if (inState.isFinal(initVar)) {
            System.out.println("Final variable being assigned.");
            System.exit(0);
        }

        // Init clause always executes -> initVar is definitely initialized.
        DataFlowState postInitState = inState.generateOutState(initVar, false);

        // Validate condition (f6) with postInitState (side-effect only).
        n.f6.accept(this, postInitState);

        // Analyze body (f12): catch errors inside; initialization effects discarded.
        DataFlowState bodyOutState = (DataFlowState) n.f12.accept(this, postInitState);
        if (bodyOutState == null) bodyOutState = postInitState;

        // (b) Check update target for final violation before validating update RHS.
        if (bodyOutState.isFinal(updateVar)) {
            System.out.println("Final variable being assigned.");
            System.exit(0);
        }

        // Validate update RHS (f10) with bodyOutState (update runs after body).
        n.f10.accept(this, bodyOutState);

        // OUT = postInitState (only the init clause is guaranteed to execute).
        return postInitState;
    }

    // =========================================================================
    // PHASE 4 -- READ VALIDATION
    // =========================================================================

    /**
     * Identifier (read position): checks for declared-but-not-initialized.
     *
     * Identifier nodes appear in two roles:
     *   (a) As an r-value (read): this visitor is invoked for all expression
     *       traversals.  A declared-but-uninitialized read triggers the error.
     *   (b) As a class/type/method name: those names are never registered in
     *       the method-scope registry, so isDeclared() = false -> silently OK.
     *
     * Note: The l-value (assignment target) Identifiers are handled directly
     * by AssignmentStatement and ForStatement -- they extract the name via
     * n.f0.f0.tokenImage and do NOT call accept() on the target identifier,
     * so this visitor is NOT invoked for them.
     *
     * Error condition: isDeclared(name) AND NOT isInitialized(name)
     */
    @Override
    public DataFlowState visit(Identifier n, DataFlowState inState) {
        String varName = n.f0.tokenImage;
        if (inState.isDeclared(varName) && !inState.isInitialized(varName)) {
            System.out.println("Uninitialized variable found.");
            System.exit(0);
        }
        return inState;
    }

    /**
     * NodeToken: terminal tokens (operators, keywords, integer literals, etc.).
     * Pass state through without modification.
     */
    @Override
    public DataFlowState visit(NodeToken n, DataFlowState inState) {
        return inState;
    }
}
