class Main {
public static void main(String[] args) {
OrTest t0;
int t1;
t0 = new OrTest();
t1 = t0.run();
System.out.println(t1);
}
}
class OrTest {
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
t0 = false;
a = t0;
t1 = true;
b = t1;
if (a)
{
t2 = true;
}
else
{
t2 = b;
}
c = t2;
t3 = 0;
result = t3;
if (c)
{
t4 = 10;
result = t4;
}
else
{
t5 = 20;
result = t5;
}
return result;
}
}
