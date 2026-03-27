class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// ArrayLength (read position) -- FAIL: Uninitialized variable found.
// 'arr' is declared but never allocated.
// Reading 'arr.length' visits the base 'arr' as a PrimaryExpression -> Identifier.
// The Identifier visitor detects that 'arr' is declared-but-uninitialized.
// Expected Output: Uninitialized variable found.
class ArrayLengthUninitTest {
    public int testMethod() {
        int[] arr;
        int len;
        len = arr.length;
        return len;
    }
}
