class Main {
    public static void main(String[] args) {
        System.out.println(new CompareTest().run());
    }
}

class CompareTest {
    public int run() {
        int a;
        int b;
        int result;
        a = 5;
        b = 10;
        result = 0;
        if (a < b) {
            result = 1;
        } else {
            result = 2;
        }
        return result;
    }
}
