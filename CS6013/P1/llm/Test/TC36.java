class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// ArrayLookup (read position) -- FAIL: Uninitialized variable found.
// 'arr' is properly allocated; 'idx' is declared but never initialized.
// Reading 'arr[idx]' visits the index 'idx' as a PrimaryExpression -> Identifier.
// The Identifier visitor detects that 'idx' is declared-but-uninitialized.
// Expected Output: Uninitialized variable found.
class ArrayReadUninitIdxTest {
    public int testMethod() {
        int[] arr;
        int idx;
        int val;
        arr = new int[5];
        val = arr[idx];
        return val;
    }
}
