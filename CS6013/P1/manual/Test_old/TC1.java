class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

class FinalTest {
    public int testMethod() {
        final int x = 10;
        x = 20; // Semantic Error here
        //Expected Output: Final variable being assigned.
        return x;
    }
}