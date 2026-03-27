class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

class LogicTest {
    public int testMethod(boolean paramFlag) {
        boolean flagA;
        boolean flagB;
        boolean result;
        
        flagA = true;
        
        // Semantic Error: 'flagB' is uninitialized!
        // The AST traversal must reach the right side of the '&'
        if (flagA & !flagB) {//Expected Output: Uninitialized variable found.
            result = true;
        } else {
            result = false;
        }
        
        return 1;
    }
}