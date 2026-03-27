class Main {
    public static void main(String[] args) {
        System.out.println(new Nested().compute(3, 4, 5));
    }
}

class Nested {
    public int compute(int a, int b, int c) {
        int result;
        result = (a + b) * c;
        return result;
    }
}
