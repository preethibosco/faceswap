class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// For within while -- FAIL: Final variable being assigned.
// 'step' is declared final and initialized to 1.
// It is legally READ in the for-loop update expression (j = j + step).
// However, 'step = 2' in the while body attempts to reassign it, which is illegal.
class ForInWhileFinalTest {
    public int testMethod(int n) {
        final int step = 1;
        int i;
        int j;
        int sum;
        sum = 0;
        i = 0;
        while (i < n) {
            for (j = 0; j < n; j = j + step) {
                sum = sum + j;
            }
            step = 2;
            i = i + 1;
        }
        return sum;
    }
}
