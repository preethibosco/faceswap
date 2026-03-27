class Main {
public static void main(String[] args) {
WhileComplex t0;
int t1;
t0 = new WhileComplex();
t1 = t0.run();
System.out.println(t1);
}
}
class WhileComplex {
public int run() {
int i;
int sum;
int limit;
int t0;
int t1;
int t2;
boolean t3;
int t4;
t0 = 0;
i = t0;
t1 = 0;
sum = t1;
t2 = 5;
limit = t2;
t3 = i < limit;
while (t3)
{
sum = sum + i;
t4 = 1;
i = i + t4;
t3 = i < limit;
}
return sum;
}
}
