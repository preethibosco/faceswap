class Main {
    public static void main(String[] args) {
        System.out.println(new Foo().compute(5, 10));
    }
}

class Foo {
    int x;

    public int compute(int a, int b) {
        final int c = a + b;
        int result;
        result = c * a;
        return result + c;
    }

    public int simple(int n) {
        int i;
        int sum;
        sum = 0;
        for (i = 0; i < n; i = i + 1) {
            sum = sum + i;
        }
        return sum;
    }

    public boolean check(boolean a, boolean b) {
        return a & b;
    }
}
