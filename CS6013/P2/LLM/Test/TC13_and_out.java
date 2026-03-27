class Main {
public static void main(String[] args) {
AndTest t0;
int t1;
t0 = new AndTest();
t1 = t0.run();
System.out.println(t1);
}
}
class AndTest {
public int run() {
boolean a;
boolean b;
boolean c;
int result;
boolean t0;
boolean t1;
boolean t2;
int t3;
int t4;
int t5;
t0 = true;
a = t0;
t1 = true;
b = t1;
if (a)
{
t2 = b;
}
else
{
t2 = false;
}
c = t2;
t3 = 0;
result = t3;
if (c)
{
t4 = 1;
result = t4;
}
else
{
t5 = 0;
result = t5;
}
return result;
}
}
