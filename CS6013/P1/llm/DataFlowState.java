import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;

/**
 * Immutable data-flow state for one method scope.
 *
 * --- Lattice Theory Background -------------------------------------------
 * Modern industrial compilers (LLVM, OpenJDK javac) represent data-flow
 * facts as elements of a finite lattice (L, sqsubseteq, top, bot, join, meet).
 *
 * For "Definite Assignment" (must-reach initialization):
 *   Universe  : all local variables declared in the current method scope.
 *   Lattice   : (2^Vars, superset, empty, Vars, union, intersect)
 *               -- top  = Vars  (everything initialized)
 *               -- bot  = empty (nothing initialized)
 *   Transfer  : OUT[s] = GEN[s] union (IN[s] - KILL[s])
 *               -- GEN[x = e]  = {x}  (a definition is generated)
 *               -- KILL[x = e] = {}   (single-var tracking; no other defs killed)
 *   Join (meet): intersect  (must-reach: a var is guaranteed initialized only
 *               when it is initialized on EVERY predecessor path)
 *
 * LLVM uses the same lattice for SSA liveness / dominance-based analysis.
 * OpenJDK's definite-assignment pass (JLS section 16) uses an identical
 * bit-vector formulation with separate DA/DU (definitely-assigned /
 * definitely-unassigned) sets.
 *
 * --- Implementation -------------------------------------------------------
 * Three orthogonal BitSet vectors per state:
 *   declaredLocals   -- set at declaration (SimpleVarDeclaration / param).
 *   finalLocals      -- set for variables declared with "final".
 *   initializedLocals-- the flowing DA set: set on ALL paths to this point.
 *
 * State objects are immutable; every operation returns a new DataFlowState.
 * This makes it safe to share state references across diverging branches.
 */
public class DataFlowState {

    // --- Shared per-method-scope metadata ------------------------------------

    /**
     * Maps variable name to a stable bit index for this method scope.
     * Shared by ALL DataFlowState instances inside the same method
     * (they all reference the same Map object).
     */
    private final Map<String, Integer> registry;

    /**
     * Shared, mutable counter for the next free bit index.
     * Boxed in an int[1] so it can be shared across immutable state objects.
     */
    private final int[] nextBit;

    // --- Flow-insensitive facts (constant for the method's lifetime) ----------
    private final BitSet declaredLocals;   // variables that exist in scope
    private final BitSet finalLocals;      // variables declared with "final"

    // --- Flow-sensitive DA set -----------------------------------------------
    private final BitSet initializedLocals; // variables definitely assigned here

    // --- Constructor (private; use factory / fluent methods) -----------------

    private DataFlowState(Map<String, Integer> registry, int[] nextBit,
                          BitSet declared, BitSet finals, BitSet initialized) {
        this.registry          = registry;
        this.nextBit           = nextBit;
        this.declaredLocals    = declared;
        this.finalLocals       = finals;
        this.initializedLocals = initialized;
    }

    // --- Factory -------------------------------------------------------------

    /**
     * Creates a blank state for the start of a new method scope.
     * All three bit-vectors are empty; the registry is fresh.
     */
    public static DataFlowState createEmpty() {
        return new DataFlowState(
            new HashMap<>(), new int[]{0},
            new BitSet(), new BitSet(), new BitSet()
        );
    }

    // --- Registry management -------------------------------------------------

    /**
     * Assigns a stable bit index to {@code name}.
     * Idempotent: calling twice returns the same index.
     */
    private int register(String name) {
        Integer idx = registry.get(name);
        if (idx == null) {
            idx = nextBit[0]++;
            registry.put(name, idx);
        }
        return idx;
    }

    // --- Queries -------------------------------------------------------------

    /** True iff {@code name} was declared (via SimpleVarDeclaration or parameter). */
    public boolean isDeclared(String name) {
        Integer idx = registry.get(name);
        return idx != null && declaredLocals.get(idx);
    }

    /** True iff {@code name} was declared with the {@code final} modifier. */
    public boolean isFinal(String name) {
        Integer idx = registry.get(name);
        return idx != null && finalLocals.get(idx);
    }

    /**
     * True iff {@code name} is definitely assigned at this program point.
     * "Definitely assigned" means every path from the method entry to here
     * passes through at least one assignment to this variable.
     */
    public boolean isInitialized(String name) {
        Integer idx = registry.get(name);
        return idx != null && initializedLocals.get(idx);
    }

    // --- State-producing operations (each returns a NEW immutable state) ------

    /**
     * OUT = IN with varName added to declaredLocals but NOT to initializedLocals.
     * Used for SimpleVarDeclaration ("Type varName;").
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
     * Transfer function for an assignment: OUT = IN union {varName}.
     * Marks varName as declared and definitely initialized.
     * If isFinal is true, also sets the final bit (for FinalVarDeclaration).
     */
    public DataFlowState generateOutState(String varName, boolean isFinal) {
        int idx = register(varName);
        BitSet newDec  = (BitSet) declaredLocals.clone();
        BitSet newFin  = (BitSet) finalLocals.clone();
        BitSet newInit = (BitSet) initializedLocals.clone();
        newDec.set(idx);
        if (isFinal) newFin.set(idx);
        newInit.set(idx);
        return new DataFlowState(registry, nextBit, newDec, newFin, newInit);
    }

    /**
     * Join operator for must-reach analysis: OUT = this INTERSECT other.
     * Used at if-else merge points (conservative approximation).
     *
     * A variable is definitely assigned after a branch only if it was
     * assigned on EVERY branch leading to the merge point.
     * Flow-insensitive sets (declared, final) are propagated from this state.
     */
    public DataFlowState intersect(DataFlowState other) {
        BitSet mergedInit = (BitSet) this.initializedLocals.clone();
        mergedInit.and(other.initializedLocals);  // intersection = must-reach meet
        return new DataFlowState(registry, nextBit,
            (BitSet) declaredLocals.clone(),
            (BitSet) finalLocals.clone(),
            mergedInit);
    }
}
