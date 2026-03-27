class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// CompareExpression -- FAIL: Uninitialized variable found.
// 'x' is declared but never initialized.
// The if condition 'x < 5' is a CompareExpression; visiting its left
// PrimaryExpression finds 'x' declared-but-uninitialized.
// Expected Output: Uninitialized variable found.
class CompareExprUninitTest {
    public int testMethod() {
        int x;
        int result;
        result = 0;
        if (x < 5) {
            result = 1;
        } else {
            result = 2;
        }
        return result;
    }
}
