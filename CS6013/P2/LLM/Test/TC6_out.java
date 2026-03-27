class Main {
public static void main(String[] args) {
Nested t0;
int t1;
int t2;
int t3;
int t4;
t0 = new Nested();
t1 = 3;
t2 = 4;
t3 = 5;
t4 = t0.compute(t1, t2, t3);
System.out.println(t4);
}
}
class Nested {
public int compute(int a, int b, int c) {
int result;
int t0;
t0 = a + b;
result = t0 * c;
return result;
}
}
