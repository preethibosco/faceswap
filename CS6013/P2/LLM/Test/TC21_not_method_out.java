class Main {
public static void main(String[] args) {
NotMethodTest t0;
int t1;
t0 = new NotMethodTest();
t1 = t0.run();
System.out.println(t1);
}
}
class Checker {
public boolean check(int n) {
boolean res;
int t0;
boolean t1;
boolean t2;
boolean t3;
t0 = 0;
t1 = t0 < n;
if (t1)
{
t2 = true;
res = t2;
}
else
{
t3 = false;
res = t3;
}
return res;
}
}
class NotMethodTest {
public int run() {
Checker c;
int result;
Checker t0;
int t1;
boolean t2;
boolean t3;
int t4;
int t5;
t0 = new Checker();
c = t0;
t1 = 10;
t2 = c.check(t1);
t3 = !t2;
if (t3)
{
t4 = 0;
result = t4;
}
else
{
t5 = 42;
result = t5;
}
return result;
}
}
