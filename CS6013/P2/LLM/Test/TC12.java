class Main {
    public static void main(String[] args) {
        System.out.println(new NotMsgTest().run());
    }
}

class NotMsgTest {
    public boolean isPositive(int n) {
        boolean result;
        if (0 < n) {
            result = true;
        } else {
            result = false;
        }
        return result;
    }

    public int run() {
        int result;
        if (!this.isPositive(5)) {
            result = 0;
        } else {
            result = 1;
        }
        return result;
    }
}
