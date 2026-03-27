class Main {
    public static void main(String[] args) {
        System.out.println(new AndTest().run());
    }
}

class AndTest {
    public int run() {
        boolean a;
        boolean b;
        boolean c;
        int result;
        a = true;
        b = true;
        c = a & b;
        result = 0;
        if (c) {
            result = 1;
        } else {
            result = 0;
        }
        return result;
    }
}
