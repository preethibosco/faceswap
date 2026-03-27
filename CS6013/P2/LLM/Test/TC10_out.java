class Main {
public static void main(String[] args) {
Factorial t0;
int t1;
int t2;
t0 = new Factorial();
t1 = 10;
t2 = t0.compute(t1);
System.out.println(t2);
}
}
class Factorial {
public int compute(int n) {
int result;
int t0;
boolean t1;
int t2;
int t3;
int t4;
int t5;
t0 = 1;
t1 = n < t0;
if (t1)
{
t2 = 1;
result = t2;
}
else
{
t3 = 1;
t4 = n - t3;
t5 = this.compute(t4);
result = n * t5;
}
return result;
}
}
