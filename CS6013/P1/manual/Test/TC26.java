class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// If within for -- FAIL: Uninitialized variable found.
// In the for body, the if-then branch initializes 'partial' (partial = i),
// but the else branch does NOT initialize 'partial' (only updates 'result').
// Intersection of then/else paths leaves 'partial' uninitialized.
// 'result = result + partial' then reads the uninitialized 'partial'.
class IfInForUninitTest {
    public int testMethod(int n) {
        int i;
        int result;
        int partial;
        result = 0;
        for (i = 0; i < n; i = i + 1) {
            if (i < 5) {
                partial = i;
            } else {
                result = result + 1;
            }
            result = result + partial;
        }
        return result;
    }
}
