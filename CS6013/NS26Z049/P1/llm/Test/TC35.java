class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// ArrayLookup (read position) -- FAIL: Uninitialized variable found.
// 'arr' is declared but never allocated.
// Reading 'arr[0]' visits the base 'arr' as a PrimaryExpression -> Identifier.
// The Identifier visitor detects that 'arr' is declared-but-uninitialized.
// This differs from TC6, which tests the WRITE side (arr[i] = v).
// Expected Output: Uninitialized variable found.
class ArrayReadUninitBaseTest {
    public int testMethod() {
        int[] arr;
        int idx;
        int val;
        idx = 0;
        val = arr[idx];
        return val;
    }
}
