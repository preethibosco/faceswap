class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Tests conservative while-loop analysis vs. for-loop init-clause leaking.
//
// Issue 1 (while): Loop body may never execute, so 'a' is NOT guaranteed
//   to be initialized after the while loop. Returning 'a' is an error.
//
// Issue 2 (for): The init clause 'b = 0' always executes before any condition
//   check, so 'b' IS guaranteed to be initialized after the for loop.
//   'c = b' is therefore legal.
//
// Expected Output: Uninitialized variable found.
class LoopTest {
    public int testMethod() {
        int a;
        int b;
        int c;
        while (false) {
            a = 100;
        }
        for (b = 0; false; b = b + 1) {
        }
        c = b;
        return a;
    }
}
