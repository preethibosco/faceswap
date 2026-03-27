class Main {
public static void main(String[] args) {
ArrayTest t0;
int t1;
t0 = new ArrayTest();
t1 = t0.run();
System.out.println(t1);
}
}
class ArrayTest {
public int run() {
int[] arr;
int len;
int i;
int sum;
int tmp;
int t0;
int[] t1;
int t2;
int t3;
int t4;
int t5;
int t6;
int t7;
int t8;
int t9;
int t10;
int t11;
int t12;
int t13;
boolean t14;
int t15;
t0 = 5;
t1 = new int[t0];
arr = t1;
t2 = 0;
t3 = 10;
arr[t2] = t3;
t4 = 1;
t5 = 20;
arr[t4] = t5;
t6 = 2;
t7 = 30;
arr[t6] = t7;
t8 = 3;
t9 = 40;
arr[t8] = t9;
t10 = 4;
t11 = 50;
arr[t10] = t11;
len = arr.length;
t12 = 0;
sum = t12;
t13 = 0;
i = t13;
t14 = i < len;
while (t14)
{
tmp = arr[i];
sum = sum + tmp;
t15 = 1;
i = i + t15;
t14 = i < len;
}
return sum;
}
}
