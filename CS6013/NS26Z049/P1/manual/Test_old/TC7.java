class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// Tests that a local variable shadowing a class field does NOT inherit
// the field's implicit initialization.
// 'data' as a class field is implicitly initialized (tracked at class scope).
// 'data' declared inside testMethod() is a distinct local variable that
// starts uninitialized. Reading it before assignment is an error.
//
// Expected Output: Uninitialized variable found.
class ShadowTest {
    int data;

    public int testMethod() {
        int data;
        int result;
        result = data;
        return result;
    }
}
