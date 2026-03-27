class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// For within while -- OK.
// 'sum' and 'i' are initialized before the while loop.
// 'j' is initialized by the for-loop init clause on every iteration of the outer while.
// 'sum' is initialized before the while, so it survives the conservative while analysis.
// Returning 'sum' is safe.
class ForInWhileOkTest {
    public int testMethod(int n) {
        int i;
        int j;
        int sum;
        sum = 0;
        i = 0;
        while (i < n) {
            for (j = 0; j < n; j = j + 1) {
                sum = sum + j;
            }
            i = i + 1;
        }
        return sum;
    }
}
