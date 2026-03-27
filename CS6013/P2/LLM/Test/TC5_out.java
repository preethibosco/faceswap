class Main {
public static void main(String[] args) {
WhileTest t0;
int t1;
int t2;
t0 = new WhileTest();
t1 = 10;
t2 = t0.run(t1);
System.out.println(t2);
}
}
class WhileTest {
public int run(int n) {
int sum;
int i;
int t0;
int t1;
boolean t2;
int t3;
t0 = 0;
sum = t0;
t1 = 0;
i = t1;
t2 = i < n;
while (t2)
{
sum = sum + i;
t3 = 1;
i = i + t3;
t2 = i < n;
}
return sum;
}
}
