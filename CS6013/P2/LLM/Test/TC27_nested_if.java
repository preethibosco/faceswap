class Main {
    public static void main(String[] args) {
        System.out.println(new NestedIf().run());
    }
}

class NestedIf {
    public int run() {
        int a;
        int b;
        int result;
        a = 5;
        b = 10;
        if (a < b) {
            if (b < a) {
                result = 1;
            } else {
                result = 2;
            }
        } else {
            result = 3;
        }
        return result;
    }
}
