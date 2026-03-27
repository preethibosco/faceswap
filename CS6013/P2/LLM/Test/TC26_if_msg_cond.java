class Main {
    public static void main(String[] args) {
        System.out.println(new IfMsgTest().run());
    }
}

class IfMsgTest {
    public boolean check(int n) {
        boolean r;
        if (0 < n) {
            r = true;
        } else {
            r = false;
        }
        return r;
    }

    public int run() {
        int result;
        if (this.check(5)) {
            result = 10;
        } else {
            result = 20;
        }
        return result;
    }
}
