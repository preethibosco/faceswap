class Main {
public static void main(String[] args) {
Child t0;
int t1;
t0 = new Child();
t1 = t0.getValue();
System.out.println(t1);
}
}
class Parent {
int val;
public int getValue() {
return val;
}
}
class Child extends Parent {
public int getValue() {
Child t0;
int t1;
t0 = this;
t1 = 42;
t0.val = t1;
return val;
}
}
