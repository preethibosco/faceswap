class Main {
    public static void main(String[] args) {
        System.out.println(new TestClass().run());
    }
}

class TestClass {
    int field1;
    int field2;

    public int run() {
        int x;
        int y;
        int z;
        int[] arr;
        x = 10;
        y = 20;
        z = x + y;
        this.field1 = z;
        this.field2 = x * y;
        arr = new int[z];
        arr[0] = x;
        arr[1] = y;
        return field1 + field2;
    }
}
