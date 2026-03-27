class Main {
    public static void main(String[] args) {
        System.out.println(new FieldThis().run());
    }
}

class FieldThis {
    int x;
    int y;

    public int run() {
        int sum;
        this.x = 100;
        this.y = 200;
        sum = x + y;
        return sum;
    }
}
