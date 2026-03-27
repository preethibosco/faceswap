class Main {
    public static void main(String[] args) {
        System.out.println(new NestedLogic().run());
    }
}

class NestedLogic {
    public int run() {
        boolean a;
        boolean b;
        boolean c;
        boolean d;
        int result;
        a = true;
        b = false;
        c = true;
        d = (a & c) | b;
        result = 0;
        if (d) {
            result = 100;
        } else {
            result = 200;
        }
        return result;
    }
}
