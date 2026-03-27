class Main {
    public static void main(String[] args) {
        System.out.println(new MethodAnd().run());
    }
}

class MethodAnd {
    public boolean isPositive(int n) {
        boolean res;
        if (0 < n) {
            res = true;
        } else {
            res = false;
        }
        return res;
    }

    public int run() {
        boolean a;
        boolean b;
        boolean c;
        int result;
        a = (this.isPositive(5));
        b = (this.isPositive(3));
        c = a & b;
        result = 0;
        if (c) {
            result = 77;
        } else {
            result = 88;
        }
        return result;
    }
}
