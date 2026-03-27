class Main {
    public static void main(String[] args) {
        System.out.println(new NotMethodTest().run());
    }
}

class Checker {
    public boolean check(int n) {
        boolean res;
        if (0 < n) {
            res = true;
        } else {
            res = false;
        }
        return res;
    }
}

class NotMethodTest {
    public int run() {
        Checker c;
        int result;
        c = new Checker();
        if (!(c.check(10))) {
            result = 0;
        } else {
            result = 42;
        }
        return result;
    }
}
