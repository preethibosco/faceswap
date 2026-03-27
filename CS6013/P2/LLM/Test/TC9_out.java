class Main {
public static void main(String[] args) {
NotTest t0;
int t1;
t0 = new NotTest();
t1 = t0.run();
System.out.println(t1);
}
}
class NotTest {
public int run() {
boolean flag;
int result;
boolean t0;
int t1;
boolean t2;
int t3;
int t4;
t0 = true;
flag = t0;
t1 = 0;
result = t1;
t2 = !flag;
if (t2)
{
t3 = 1;
result = t3;
}
else
{
t4 = 2;
result = t4;
}
return result;
}
}
