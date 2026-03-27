class Main {
    public static void main(String[] args) {
        System.out.println(new NotTest().run());
    }
}

class NotTest {
    public int run() {
        boolean flag;
        int result;
        flag = true;
        result = 0;
        if (!flag) {
            result = 1;
        } else {
            result = 2;
        }
        return result;
    }
}
