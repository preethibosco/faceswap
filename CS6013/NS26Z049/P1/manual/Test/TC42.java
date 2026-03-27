class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Multiple methods in same class -- FAIL: Final variable being assigned.
// method1() is clean.
// method2() attempts to reassign a final variable.
// Each method gets a fresh data-flow scope; the error in method2 is caught.
// Expected Output: Final variable being assigned.
class MultiMethodFinalTest {
    public int method1(int x) {
        int a;
        a = x + 1;
        return a;
    }

    public int method2() {
        final int b = 5;
        b = 10;
        return b;
    }
}
