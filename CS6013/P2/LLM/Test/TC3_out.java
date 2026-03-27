class Main {
public static void main(String[] args) {
TestClass t0;
int t1;
t0 = new TestClass();
t1 = t0.run();
System.out.println(t1);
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
int t0;
int t1;
TestClass t2;
TestClass t3;
int t4;
int[] t5;
int t6;
int t7;
int t8;
t0 = 10;
x = t0;
t1 = 20;
y = t1;
z = x + y;
t2 = this;
t2.field1 = z;
t3 = this;
t4 = x * y;
t3.field2 = t4;
t5 = new int[z];
arr = t5;
t6 = 0;
arr[t6] = x;
t7 = 1;
arr[t7] = y;
t8 = field1 + field2;
return t8;
}
}
