class Main {
public static void main(String[] args) {
NestedIf t0;
int t1;
t0 = new NestedIf();
t1 = t0.run();
System.out.println(t1);
}
}
class NestedIf {
public int run() {
int a;
int b;
int result;
int t0;
int t1;
boolean t2;
boolean t3;
int t4;
int t5;
int t6;
t0 = 5;
a = t0;
t1 = 10;
b = t1;
t2 = a < b;
if (t2)
{
t3 = b < a;
if (t3)
{
t4 = 1;
result = t4;
}
else
{
t5 = 2;
result = t5;
}
}
else
{
t6 = 3;
result = t6;
}
return result;
}
}
