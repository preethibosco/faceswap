class Main {
public static void main(String[] args) {
A t0;
int t1;
t0 = new A();
t1 = t0.go();
System.out.println(t1);
}
}
class A {
public int go() {
B b;
C c;
int r1;
int r2;
B t0;
C t1;
int t2;
t0 = new B();
b = t0;
t1 = new C();
c = t1;
r1 = b.val();
r2 = c.val();
t2 = r1 + r2;
return t2;
}
}
class B {
public int val() {
int t0;
t0 = 10;
return t0;
}
}
class C extends B {
public int val() {
int t0;
t0 = 20;
return t0;
}
}
