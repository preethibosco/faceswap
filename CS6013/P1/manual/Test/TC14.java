class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

class FinalDependencyTest {
    public int testMethod() {
        int uninitVar;
        
        // Semantic Error: 'uninitVar' is evaluated on the RHS 
        // before it has been assigned a value!
        final int myFinal = uninitVar; 
        
        return myFinal;
    }
}