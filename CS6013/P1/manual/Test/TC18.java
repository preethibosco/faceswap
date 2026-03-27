class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Nested while -- FAIL: Final variable being assigned.
// 'limit' is declared final and initialized to 10.
// Inside the inner while body, 'limit = 5' attempts to reassign
// the final variable, which is illegal.
class NestedWhileFinalTest {
    public int testMethod(int n) {
        final int limit = 10;
        int i;
        int j;
        i = 0;
        while (i < n) {
            j = 0;
            while (j < limit) {
                limit = 5;
                j = j + 1;
            }
            i = i + 1;
        }
        return i;
    }
}
