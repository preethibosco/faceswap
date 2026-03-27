class Main {
    public static void main(String[] args) {
        System.out.println(new OrTest().run());
    }
}

class OrTest {
    public int run() {
        boolean a;
        boolean b;
        boolean c;
        int result;
        a = false;
        b = true;
        c = a | b;
        result = 0;
        if (c) {
            result = 10;
        } else {
            result = 20;
        }
        return result;
    }
}
