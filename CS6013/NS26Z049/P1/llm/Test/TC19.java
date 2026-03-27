class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Nested if -- OK.
// 'result' is initialized in ALL branches of the nested if/else tree:
//   outer-then / inner-then  : result = 1
//   outer-then / inner-else  : result = 2
//   outer-else               : result = 3
// Intersection of all paths guarantees 'result' is initialized before return.
class NestedIfOkTest {
    public int testMethod(int x) {
        int result;
        if (x < 10) {
            if (x < 5) {
                result = 1;
            } else {
                result = 2;
            }
        } else {
            result = 3;
        }
        return result;
    }
}
