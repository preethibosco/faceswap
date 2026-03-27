class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Tests that writing to an unallocated array is caught.
// 'myArr' is declared but never assigned (never allocated with new int[...]).
// The ArrayAssignmentStatement visitor checks that the array reference
// is initialized before allowing indexed writes into it.
//
// Expected Output: Uninitialized variable found.
class UnallocatedArrayTest {
    public int testMethod() {
        int[] myArr;
        int index;
        int value;
        index = 0;
        myArr[index] = 100;
        value = myArr.length;
        return value;
    }
}
