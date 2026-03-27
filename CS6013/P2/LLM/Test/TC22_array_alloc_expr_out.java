class Main {
public static void main(String[] args) {
ArrayAllocTest t0;
int t1;
t0 = new ArrayAllocTest();
t1 = t0.run();
System.out.println(t1);
}
}
class ArrayAllocTest {
public int run() {
int[] arr;
int size;
int result;
int t0;
int[] t1;
int t2;
int t3;
int t4;
int t5;
int t6;
int t7;
int t8;
t0 = 3;
size = t0;
t1 = new int[size];
arr = t1;
t2 = 0;
t3 = 100;
arr[t2] = t3;
t4 = 1;
t5 = 200;
arr[t4] = t5;
t6 = 2;
t7 = 300;
arr[t6] = t7;
t8 = 0;
result = arr[t8];
return result;
}
}
