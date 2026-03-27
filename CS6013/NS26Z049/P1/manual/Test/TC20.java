class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Nested if -- FAIL: Uninitialized variable found.
// 'result' is NOT initialized on the path:
//   outer-then / inner-else  (only 'temp' is set there)
// Intersection of outer-then paths leaves 'result' uninitialized.
// Even though outer-else initializes 'result', the outer intersection
// of (outer-then-result=uninit) and (outer-else-result=init) is uninit.
// Returning 'result' triggers the error.
class NestedIfUninitTest {
    public int testMethod(int x) {
        int result;
        int temp;
        if (x < 10) {
            if (x < 5) {
                result = 1;
                temp = 100;
            } else {
                temp = 200;
            }
        } else {
            result = 3;
            temp = 300;
        }
        return result;
    }
}
