class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Nested while -- OK.
// All variables are properly initialized before every use.
// count and i are initialized before the outer while.
// j is initialized at the top of the outer while body.
// After both loops, count is the result of two nested counters.
class NestedWhileOkTest {
    public int testMethod(int n) {
        int i;
        int j;
        int count;
        i = 0;
        count = 0;
        while (i < n) {
            j = 0;
            while (j < n) {
                count = count + 1;
                j = j + 1;
            }
            i = i + 1;
        }
        return count;
    }
}
