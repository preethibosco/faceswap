class Main {
public static void main(String[] args) {
IfMsgTest t0;
int t1;
t0 = new IfMsgTest();
t1 = t0.run();
System.out.println(t1);
}
}
class IfMsgTest {
public boolean check(int n) {
boolean r;
int t0;
boolean t1;
boolean t2;
boolean t3;
t0 = 0;
t1 = t0 < n;
if (t1)
{
t2 = true;
r = t2;
}
else
{
t3 = false;
r = t3;
}
return r;
}
public int run() {
int result;
int t0;
boolean t1;
int t2;
int t3;
t0 = 5;
t1 = this.check(t0);
if (t1)
{
t2 = 10;
result = t2;
}
else
{
t3 = 20;
result = t3;
}
return result;
}
}
