class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// For within while -- FAIL: Uninitialized variable found.
// 'i' is declared but never initialized before the while condition 'i < n'.
// The visitor detects 'i' is declared and uninitialized at the condition check.
class ForInWhileUninitTest {
    public int testMethod(int n) {
        int i;
        int j;
        int sum;
        sum = 0;
        while (i < n) {
            for (j = 0; j < n; j = j + 1) {
                sum = sum + j;
            }
            i = i + 1;
        }
        return sum;
    }
}
