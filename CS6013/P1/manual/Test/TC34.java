class Main {
    public static void main(String[] args) {
        System.out.println(1);
    }
}

// ClassExtendsDeclaration -- OK.
// All variables are correctly initialized before use.
// 'area' is initialized with the return value of a method call on 'this'.
// Expected Output: No issue with variables.
class Vehicle {}

class Car extends Vehicle {
    public int computeArea(int w, int h) {
        int area;
        area = w * h;
        return area;
    }
    public int testMethod(int x, int y) {
        int result;
        result = this.computeArea(x, y);
        return result;
    }
}
