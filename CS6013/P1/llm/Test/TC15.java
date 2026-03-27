class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Split from TC13: proves that mutating the CONTENTS of a final array reference
// is legal -- only reassigning the reference itself is an error.
// TC13 tests: arr = new int[10]  --> Final variable being assigned.
// TC15 tests: arr[0] = 100       --> No issue with variables.
class FinalArrayMutationOkTest {
    public int testMethod() {
        final int[] arr = new int[5];
        arr[0] = 100;
        return arr[0];
    }
}
