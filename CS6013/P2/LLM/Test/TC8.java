class Main {
    public static void main(String[] args) {
        System.out.println(new ArrayTest().run());
    }
}

class ArrayTest {
    public int run() {
        int[] arr;
        int len;
        int i;
        int sum;
        int tmp;
        arr = new int[5];
        arr[0] = 10;
        arr[1] = 20;
        arr[2] = 30;
        arr[3] = 40;
        arr[4] = 50;
        len = arr.length;
        sum = 0;
        i = 0;
        while (i < len) {
            tmp = arr[i];
            sum = sum + tmp;
            i = i + 1;
        }
        return sum;
    }
}
