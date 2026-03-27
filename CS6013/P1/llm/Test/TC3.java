class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

class BranchTest {
    public int testMethod() {
        int x;
        int y;
        int z;
        
        if (true) {
            x = 5;
            y = 10;
        } else {
            y = 20;
            // x is intentionally left uninitialized here
        }
        
        
        z = y; // OK: y was initialized in BOTH branches
        return x; // Semantic Error here
        //Expected Output: Uninitialized variable found.
    
    }
}