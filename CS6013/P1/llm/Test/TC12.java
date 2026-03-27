class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Tests that reading an allocated array element and writing a class field
// are both legal and do not raise false-positive errors.
//
// 'arr' is properly allocated before use.
// 'this.classData = 10' is a FieldAssignmentStatement -- class fields are
//   implicitly initialized and do not affect local-variable tracking.
// 'result = arr[0]' reads the allocated array -- arr is initialized, no error.
//
// Expected Output: No issue with variables.
class SystemStateTest {
    int classData;

    public int testMethod() {
        int[] arr;
        int result;
        arr = new int[5];
        this.classData = 10;
        result = arr[0];
        return result;
    }
}
