class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// If within for -- OK.
// 'partial' is initialized in BOTH branches of the if/else inside the for body.
// The intersection of the two branches guarantees 'partial' is initialized
// before 'result = result + partial' is reached.
// 'result' is initialized before the for loop, so it survives conservative analysis.
class IfInForOkTest {
    public int testMethod(int n) {
        int i;
        int result;
        int partial;
        result = 0;
        for (i = 0; i < n; i = i + 1) {
            if (i < 5) {
                partial = i;
            } else {
                partial = 0;
            }
            result = result + partial;
        }
        return result;
    }
}
