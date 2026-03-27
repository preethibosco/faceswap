class Main {
    public static void main(String[] args) {
        System.out.println(new WhileComplex().run());
    }
}

class WhileComplex {
    public int run() {
        int i;
        int sum;
        int limit;
        i = 0;
        sum = 0;
        limit = 5;
        while (i < limit) {
            sum = sum + i;
            i = i + 1;
        }
        return sum;
    }
}
