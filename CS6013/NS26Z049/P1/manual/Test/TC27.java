class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// If within for -- FAIL: Final variable being assigned.
// 'limit' is declared final and initialized to 5.
// In the if-then branch inside the for body, 'limit = limit - 1'
// attempts to reassign the final variable, which is illegal.
class IfInForFinalTest {
    public int testMethod(int n) {
        final int limit = 5;
        int i;
        int result;
        result = 0;
        for (i = 0; i < n; i = i + 1) {
            if (i < limit) {
                limit = limit - 1;
                result = result + 1;
            } else {
                result = result + 2;
            }
        }
        return result;
    }
}
