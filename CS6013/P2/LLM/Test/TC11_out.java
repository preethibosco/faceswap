class Main {
public static void main(String[] args) {
Chained t0;
int t1;
t0 = new Chained();
t1 = t0.run();
System.out.println(t1);
}
}
class Helper {
int val;
public Helper init(int v) {
Helper t0;
Helper t1;
t0 = this;
t0.val = v;
t1 = this;
return t1;
}
public int getVal() {
return val;
}
}
class Chained {
public int run() {
Helper h;
int result;
Helper t0;
int t1;
Helper t2;
t0 = new Helper();
h = t0;
t1 = 99;
t2 = h.init(t1);
result = t2.getVal();
return result;
}
}
