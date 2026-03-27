class Main {
    public static void main(String[] args) {
        System.out.println(new FieldReadTest().run());
    }
}

class Pair {
    int x;
    int y;

    public Pair setXY(int a, int b) {
        this.x = a;
        this.y = b;
        return this;
    }

    public int getSum() {
        return x + y;
    }
}

class FieldReadTest {
    public int run() {
        Pair p;
        Pair dummy;
        int result;
        p = new Pair();
        dummy = p.setXY(10, 20);
        result = p.getSum();
        return result;
    }
}
