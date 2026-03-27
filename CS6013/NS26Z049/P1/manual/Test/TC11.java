class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

class FinalLoopTest {
    public int testMethod() {
        final int loopCounter = 0;
        int max;
        max = 10;
        
        // Semantic Error: Final variable being assigned.
        // The first clause of a for-loop is an AssignmentStatement.
        for (loopCounter = 0; loopCounter < max; loopCounter = loopCounter + 1) {//Expected Output: Final variable being assigned.
            System.out.println(loopCounter);
        }
        
        return 1;
    }
}
