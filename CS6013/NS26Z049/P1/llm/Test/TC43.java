class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Multiple methods in same class -- FAIL: Uninitialized variable found.
// method1() is clean.
// method2() has an uninitialized local variable 'c' returned.
// Each method scope is independent; the error in method2 is caught.
// Expected Output: Uninitialized variable found.
class MultiMethodUninitTest {
    public int method1(int x) {
        int a;
        a = x + 1;
        return a;
    }

    public int method2(int y) {
        int c;
        return c;
    }
}
