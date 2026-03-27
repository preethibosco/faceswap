class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// For loop -- FAIL: Uninitialized variable in condition.
// 'y' is declared but never initialized before the loop.
// The condition 'y < 10' is checked using postInitState (which only
// guarantees 'x' from the init clause); 'y' is still uninitialized there.
// Expected Output: Uninitialized variable found.
class ForCondUninitTest {
    public int testMethod(int n) {
        int x;
        int y;
        for (x = 0; y < 10; x = x + 1) {
            System.out.println(x);
        }
        return x;
    }
}
