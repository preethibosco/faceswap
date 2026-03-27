class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// BracketExpression -- FAIL: Uninitialized variable found.
// 'x' is declared but never initialized.
// 'y = (x)' has a BracketExpression as its RHS; the inner Expression
// resolves to Identifier('x'), which is declared-but-uninitialized.
// Expected Output: Uninitialized variable found.
class BracketExprUninitTest {
    public int testMethod() {
        int x;
        int y;
        y = (x);
        return y;
    }
}
