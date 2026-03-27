class Main {
    public static void main(String[] args) {
        System.out.println(new WhileTest().run(10));
    }
}

class WhileTest {
    public int run(int n) {
        int sum;
        int i;
        sum = 0;
        i = 0;
        while (i < n) {
            sum = sum + i;
            i = i + 1;
        }
        return sum;
    }
}
