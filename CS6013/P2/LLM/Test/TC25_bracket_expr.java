class Main {
    public static void main(String[] args) {
        System.out.println(new BracketTest().run());
    }
}

class BracketTest {
    public int run() {
        int a;
        int b;
        int c;
        int result;
        a = 2;
        b = 3;
        c = 5;
        result = (a + b) * c;
        return result;
    }
}
