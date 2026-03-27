class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Tests that uninitialized variables are caught inside method arguments.
// 'index' is declared but never assigned before being passed to helper().
// The visitor traverses into the ExpressionList of the MessageSend and
// detects that 'index' is declared-but-uninitialized.
//
// Expected Output: Uninitialized variable found.
class ArrayMethodTest {
    public int helper(int val) {
        return val;
    }

    public int testMethod() {
        int[] arr;
        int index;
        arr = new int[5];
        arr[0] = this.helper(index);
        return 1;
    }
}
