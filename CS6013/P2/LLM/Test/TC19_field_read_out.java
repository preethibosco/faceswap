class Main {
public static void main(String[] args) {
FieldReadTest t0;
int t1;
t0 = new FieldReadTest();
t1 = t0.run();
System.out.println(t1);
}
}
class Pair {
int x;
int y;
public Pair setXY(int a, int b) {
Pair t0;
Pair t1;
Pair t2;
t0 = this;
t0.x = a;
t1 = this;
t1.y = b;
t2 = this;
return t2;
}
public int getSum() {
int t0;
t0 = x + y;
return t0;
}
}
class FieldReadTest {
public int run() {
Pair p;
Pair dummy;
int result;
Pair t0;
int t1;
int t2;
t0 = new Pair();
p = t0;
t1 = 10;
t2 = 20;
dummy = p.setXY(t1, t2);
result = p.getSum();
return result;
}
}
