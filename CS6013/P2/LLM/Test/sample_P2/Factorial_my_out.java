class Factorial {
public static void main(String[] a) {
Fac t0;
int t1;
int t2;
t0 = new Fac();
t1 = 10;
t2 = t0.ComputeFac(t1);
System.out.println(t2);
}
}
class Fac {
public int ComputeFac(int num) {
int num_aux;
int ONE;
int t0;
boolean t1;
int t2;
int t3;
int t4;
t0 = 1;
ONE = t0;
t1 = num < ONE;
if (t1)
{
num_aux = ONE;
}
else
{
t2 = 1;
t3 = num - t2;
t4 = this.ComputeFac(t3);
num_aux = num * t4;
}
return num_aux;
}
}
