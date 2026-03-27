class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// ClassExtendsDeclaration -- FAIL: Uninitialized variable found.
// 'result' is declared inside a method of a class that extends another class.
// It is never initialized before being returned.
// Expected Output: Uninitialized variable found.
class Shape {}

class Circle extends Shape {
    public int testMethod(int radius) {
        int result;
        return result;
    }
}
