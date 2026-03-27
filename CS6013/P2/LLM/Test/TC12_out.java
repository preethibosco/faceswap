class Main {
public static void main(String[] args) {
NotMsgTest t0;
int t1;
t0 = new NotMsgTest();
t1 = t0.run();
System.out.println(t1);
}
}
class NotMsgTest {
public boolean isPositive(int n) {
boolean result;
int t0;
boolean t1;
boolean t2;
boolean t3;
t0 = 0;
t1 = t0 < n;
if (t1)
{
t2 = true;
result = t2;
}
else
{
t3 = false;
result = t3;
}
return result;
}
public int run() {
int result;
int t0;
boolean t1;
boolean t2;
int t3;
int t4;
t0 = 5;
t1 = this.isPositive(t0);
t2 = !t1;
if (t2)
{
t3 = 0;
result = t3;
}
else
{
t4 = 1;
result = t4;
}
return result;
}
}
