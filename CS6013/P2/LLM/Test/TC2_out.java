class Main {
public static void main(String[] args) {
Foo t0;
int t1;
int t2;
int t3;
t0 = new Foo();
t1 = 5;
t2 = 10;
t3 = t0.compute(t1, t2);
System.out.println(t3);
}
}
class Foo {
int x;
public int compute(int a, int b) {
int c;
int result;
int t0;
c = a + b;
result = c * a;
t0 = result + c;
return t0;
}
public int simple(int n) {
int i;
int sum;
int t0;
int t1;
int t2;
t0 = 0;
sum = t0;
t1 = 0;
t2 = 1;
for (i = t1; i < n; i = i + t2)
{
sum = sum + i;
}
return sum;
}
public boolean check(boolean a, boolean b) {
boolean t0;
if (a)
{
t0 = b;
}
else
{
t0 = false;
}
return t0;
}
}
