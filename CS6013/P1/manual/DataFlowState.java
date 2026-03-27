import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;

/**
 * Immutable Data-Flow State representing variable initialization at a specific AST node.
 *
 * Uses BitSet for O(1) set operations (union, intersection, membership).
 * All DataFlowState instances within the same method scope share a single
 * VariableRegistry that maps variable names to stable bit indices.
 */
public class DataFlowState {

    /**
     * Shared registry for one method scope: name -> bit index.
     * Shared by reference across all states produced within the same method.
     */
    private final Map<String, Integer> registry;
    private final int[] nextBit; // nextBit[0] = next available index (shared counter)

    // Flow-insensitive: static facts about the method's variables
    private final BitSet declaredLocals;
    private final BitSet finalLocals;

    // Flow-sensitive: Must-Reach Initialization data-flow set
    private final BitSet initializedLocals;

    private DataFlowState(Map<String, Integer> registry, int[] nextBit,
                          BitSet declared, BitSet finals, BitSet initialized) {
        this.registry       = registry;
        this.nextBit        = nextBit;
        this.declaredLocals = declared;
        this.finalLocals    = finals;
        this.initializedLocals = initialized;
    }

    /** Factory: fresh empty state for the start of a new method scope. */
    // In burito java we work only with method scope , no class scope & no global scope.
    public static DataFlowState createEmpty() {
        return new DataFlowState(new HashMap<>(), new int[]{0},
                                 new BitSet(), new BitSet(), new BitSet());
    }

    // -------------------------------------------------------------------------
    // Registry management
    // -------------------------------------------------------------------------

    /** Assign a stable bit index to a variable name (idempotent). */
    private int register(String name) {
        Integer idx = registry.get(name);
        if (idx == null) {
            idx = nextBit[0]++;
            registry.put(name, idx);
        }
        return idx;
    }

    // -------------------------------------------------------------------------
    // Query methods
    // -------------------------------------------------------------------------

    /** True if the variable has been declared in this scope. */
    public boolean isDeclared(String name) {
        Integer idx = registry.get(name);
        return idx != null && declaredLocals.get(idx);
    }

    /** True if the variable was declared with 'final'. */
    public boolean isFinal(String name) {
        Integer idx = registry.get(name);
        return idx != null && finalLocals.get(idx);
    }

    /** True if the variable is definitely initialized on all paths to this point. */
    public boolean isInitialized(String name) {
        Integer idx = registry.get(name);
        return idx != null && initializedLocals.get(idx);
    }

    // -------------------------------------------------------------------------
    // State-producing methods (each returns a new immutable DataFlowState)
    // -------------------------------------------------------------------------

    /**
     * Declare a variable without marking it initialized.
     * Used for SimpleVarDeclaration (type x;).
     */
    public DataFlowState withDeclared(String varName) {
        int idx = register(varName);
        BitSet newDec = (BitSet) declaredLocals.clone();
        newDec.set(idx);
        return new DataFlowState(registry, nextBit,
                                 newDec,
                                 (BitSet) finalLocals.clone(),
                                 (BitSet) initializedLocals.clone());
    }

    /**
     * Data-Flow Equation: OUT = IN union {newVar}
     * Marks the variable as declared and initialized; optionally marks it final.
     */
    public DataFlowState generateOutState(String newVar, boolean isFinal) {
        int idx = register(newVar);
        BitSet newDec  = (BitSet) declaredLocals.clone();
        BitSet newFin  = (BitSet) finalLocals.clone();
        BitSet newInit = (BitSet) initializedLocals.clone();
        newDec.set(idx);
        if (isFinal) newFin.set(idx);
        newInit.set(idx);
        return new DataFlowState(registry, nextBit, newDec, newFin, newInit);
    }

    /**
     * Data-Flow Equation for Branches: OUT = PathA intersect PathB
     * Keeps only variables initialized on BOTH paths (must-reach semantics).
     * Flow-insensitive sets (declared, final) are inherited from this state.
     */
    public DataFlowState intersect(DataFlowState other) {
        BitSet mergedInit = (BitSet) this.initializedLocals.clone();
        mergedInit.and(other.initializedLocals);
        return new DataFlowState(registry, nextBit,
                                 (BitSet) declaredLocals.clone(),
                                 (BitSet) finalLocals.clone(),
                                 mergedInit);
    }
}