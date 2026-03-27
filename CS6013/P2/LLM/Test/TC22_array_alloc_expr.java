class Main {
    public static void main(String[] args) {
        System.out.println(new ArrayAllocTest().run());
    }
}

class ArrayAllocTest {
    public int run() {
        int[] arr;
        int size;
        int result;
        size = 3;
        arr = new int[size];
        arr[0] = 100;
        arr[1] = 200;
        arr[2] = 300;
        result = arr[0];
        return result;
    }
}
