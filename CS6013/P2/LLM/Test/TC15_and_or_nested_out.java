class Main {
public static void main(String[] args) {
NestedLogic t0;
int t1;
t0 = new NestedLogic();
t1 = t0.run();
System.out.println(t1);
}
}
class NestedLogic {
public int run() {
boolean a;
boolean b;
boolean c;
boolean d;
int result;
boolean t0;
boolean t1;
boolean t2;
boolean t3;
boolean t4;
int t5;
int t6;
int t7;
t0 = true;
a = t0;
t1 = false;
b = t1;
t2 = true;
c = t2;
if (a)
{
t3 = c;
}
else
{
t3 = false;
}
if (t3)
{
t4 = true;
}
else
{
t4 = b;
}
d = t4;
t5 = 0;
result = t5;
if (d)
{
t6 = 100;
result = t6;
}
else
{
t7 = 200;
result = t7;
}
return result;
}
}
