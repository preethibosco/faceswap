class Main {
    public static void main(String[] args) {
        System.out.println(new Chained().run());
    }
}

class Helper {
    int val;

    public Helper init(int v) {
        this.val = v;
        return this;
    }

    public int getVal() {
        return val;
    }
}

class Chained {
    public int run() {
        Helper h;
        int result;
        h = new Helper();
        result = (h.init(99)).getVal();
        return result;
    }
}
