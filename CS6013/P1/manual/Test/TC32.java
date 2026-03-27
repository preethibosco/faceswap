class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// ClassExtendsDeclaration -- FAIL: Final variable being assigned.
// 'limit' is declared final and initialized to 5.
// The assignment 'limit = 10' in method body is illegal.
// ClassExtendsDeclaration must be analyzed the same as ClassDeclaration.
// Expected Output: Final variable being assigned.
class Animal {}

class Dog extends Animal {
    public int testMethod() {
        final int limit = 5;
        limit = 10;
        return limit;
    }
}
