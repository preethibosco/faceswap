class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Nested while -- FAIL: Uninitialized variable found.
// 'result' is only ever written inside the inner while body.
// Conservative must-reach analysis: the inner while may never execute,
// so 'result' is NOT guaranteed to be initialized after both loops.
// Returning 'result' triggers the error.
class NestedWhileUninitTest {
    public int testMethod(int n) {
        int i;
        int j;
        int result;
        i = 0;
        while (i < n) {
            j = 0;
            while (j < n) {
                result = j;
                j = j + 1;
            }
            i = i + 1;
        }
        return result;
    }
}
