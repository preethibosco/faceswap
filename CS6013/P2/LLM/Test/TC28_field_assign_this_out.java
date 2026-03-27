class Main {
public static void main(String[] args) {
FieldThis t0;
int t1;
t0 = new FieldThis();
t1 = t0.run();
System.out.println(t1);
}
}
class FieldThis {
int x;
int y;
public int run() {
int sum;
FieldThis t0;
int t1;
FieldThis t2;
int t3;
t0 = this;
t1 = 100;
t0.x = t1;
t2 = this;
t3 = 200;
t2.y = t3;
sum = x + y;
return sum;
}
}
