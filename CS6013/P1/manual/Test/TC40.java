class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// TimesExpression -- FAIL: Uninitialized variable found.
// 'b' is declared but never initialized.
// 'result = a * b' is a TimesExpression; the visitor traverses both
// PrimaryExpression operands and detects 'b' as uninitialized.
// Expected Output: Uninitialized variable found.
class TimesExprUninitTest {
    public int testMethod(int a) {
        int b;
        int result;
        result = a * b;
        return result;
    }
}
