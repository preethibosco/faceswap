class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

class ScopeTest {
    int classField; // Implicitly initialized

    public int testMethod(int paramVar) {
        int localVar;
        int uninitVar;
        classField = paramVar; // OK: paramVar is initialized by caller
        localVar = classField; // OK: classField is inherently initialized
        
        
        return uninitVar; // Semantic Error here
        //Expected Output: Uninitialized variable found.
    }
}
