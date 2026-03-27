class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Class field read -- OK (no false positive).
// 'counter' is a class field: implicitly initialized, not tracked in the
// method-local registry.  Reads of class fields must NOT be flagged.
// 'result' is a local that IS properly initialized before use.
// Expected Output: No issue with variables.
class ClassFieldReadTest {
    int counter;

    public int testMethod(int x) {
        int result;
        result = counter + x;
        return result;
    }
}
