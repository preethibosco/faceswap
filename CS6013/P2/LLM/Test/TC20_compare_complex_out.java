class Main {
public static void main(String[] args) {
CompareTest t0;
int t1;
t0 = new CompareTest();
t1 = t0.run();
System.out.println(t1);
}
}
class CompareTest {
public int run() {
int a;
int b;
int result;
int t0;
int t1;
int t2;
boolean t3;
int t4;
int t5;
t0 = 5;
a = t0;
t1 = 10;
b = t1;
t2 = 0;
result = t2;
t3 = a < b;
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
return result;
}
}
