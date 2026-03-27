class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// For loop -- FAIL: Uninitialized variable in init RHS.
// 'x' is declared but never initialized before the loop.
// The init expression 'i = x' is evaluated first using the incoming
// state where 'x' is still uninitialized.
// Expected Output: Uninitialized variable found.
class ForInitRHSUninitTest {
    public int testMethod() {
        int i;
        int x;
        for (i = x; i < 10; i = i + 1) {
            System.out.println(i);
        }
        return i;
    }
}
