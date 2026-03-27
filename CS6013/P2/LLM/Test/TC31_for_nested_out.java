class Main {
public static void main(String[] args) {
ForNest t0;
int t1;
t0 = new ForNest();
t1 = t0.run();
System.out.println(t1);
}
}
class ForNest {
public int run() {
int i;
int j;
int sum;
int t0;
int t1;
int t2;
int t3;
int t4;
int t5;
int t6;
int t7;
t0 = 0;
sum = t0;
t1 = 0;
t2 = 3;
t3 = 1;
for (i = t1; i < t2; i = i + t3)
{
t4 = 0;
t5 = 3;
t6 = 1;
for (j = t4; j < t5; j = j + t6)
{
t7 = 1;
sum = sum + t7;
t5 = 3;
}
t2 = 3;
}
return sum;
}
}
