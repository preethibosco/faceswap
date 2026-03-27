class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

class ForUpdateTest {
    public int testMethod() {
        int i;
        int max;
        int leakedVar;
        
        max = 0;
        
        // i is initialized (executes once before condition).
        // leakedVar is ONLY initialized in the update step.
        for (i = 0; i < max; leakedVar = 1) {//Expected Output: Uninitialized variable found.
            System.out.println(i);
        }
        
        // Semantic Error: 'leakedVar' is uninitialized!
        // If max iss 0, the loop body and update step NEVER execute.
        return leakedVar; 
    }
}
