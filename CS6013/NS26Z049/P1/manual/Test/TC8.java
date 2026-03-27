class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Tests that an uninitialized variable used as an array size is caught.
// 'size' is declared but never assigned. The array allocation expression
// 'new int[size]' uses 'size' as the Expression inside the brackets.
// The visitor traverses into the ArrayAllocationExpression and detects
// that 'size' is declared-but-uninitialized.
//
// Expected Output: Uninitialized variable found.
class ArraySizeTest {
    public int testMethod() {
        int[] arr;
        int size;
        arr = new int[size];
        return 1;
    }
}
