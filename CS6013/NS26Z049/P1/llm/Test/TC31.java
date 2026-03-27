class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// For loop -- FAIL: Uninitialized variable found.
// Conservative analysis: the for body may execute zero times.
// 'result' is ONLY initialized inside the for body.
// The for loop's OUT state is postInitState (only the init clause is
// guaranteed), so 'result' is NOT definitely initialized after the loop.
// Returning 'result' triggers the error.
// Expected Output: Uninitialized variable found.
class ForBodyInitDiscardedTest {
    public int testMethod(int n) {
        int i;
        int result;
        for (i = 0; i < n; i = i + 1) {
            result = i;
        }
        return result;
    }
}
