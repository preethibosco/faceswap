class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

class FinalArrayTest {
    public int testMethod() {
        final int[] arr = new int[5];
        
        // Semantic Error: Final variable being assigned!
        // Caught by AssignmentStatement visitor.
        arr = new int[10]; 
        
        // OK: We are mutating the heap, not reassigning the final reference.
        // Handled by ArrayAssignmentStatement visitor.
        arr[0] = 100; 
        //Noissue with variables
        return arr[0];
    }
}
