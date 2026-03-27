class Main {
    public static void main(String[] args) {
        System.out.println(new FinalTest().run());
    }
}

class FinalTest {
    public int run() {
        final int x = 10;
        final int y = 20;
        final int z = x + y;
        return z;
    }
}
