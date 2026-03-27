class Main {
public static void main(String[] args) {
MethodAnd t0;
int t1;
t0 = new MethodAnd();
t1 = t0.run();
System.out.println(t1);
}
}
class MethodAnd {
public boolean isPositive(int n) {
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
public int run() {
boolean a;
boolean b;
boolean c;
int result;
int t0;
boolean t1;
int t2;
boolean t3;
boolean t4;
int t5;
int t6;
int t7;
t0 = 5;
t1 = this.isPositive(t0);
a = t1;
t2 = 3;
t3 = this.isPositive(t2);
b = t3;
if (a)
{
t4 = b;
}
else
{
t4 = false;
}
c = t4;
t5 = 0;
result = t5;
if (c)
{
t6 = 77;
result = t6;
}
else
{
t7 = 88;
result = t7;
}
return result;
}
}
