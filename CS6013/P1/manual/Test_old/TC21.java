class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Nested if -- FAIL: Final variable being assigned.
// 'limit' is declared final and initialized to 10.
// In the inner-then branch, 'limit = 3' attempts to reassign
// the final variable, which is illegal.
class NestedIfFinalTest {
    public int testMethod(int x) {
        final int limit = 10;
        int result;
        result = 0;
        if (x < limit) {
            if (x < 5) {
                limit = 3;
                result = 1;
            } else {
                result = 2;
            }
        } else {
            result = 3;
        }
        return result;
    }
}
