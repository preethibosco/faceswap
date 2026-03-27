class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// For loop -- FAIL: Uninitialized variable in update RHS.
// 'y' is declared but never initialized anywhere.
// The update expression 'x = y + 1' reads 'y' via bodyOutState,
// which still has 'y' as declared-but-uninitialized (body is empty).
// Expected Output: Uninitialized variable found.
class ForUpdateRHSUninitTest {
    public int testMethod() {
        int x;
        int y;
        for (x = 0; x < 10; x = y + 1) {
            System.out.println(x);
        }
        return x;
    }
}
