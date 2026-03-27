class MoreThan4 {
public static void main(String[] a) {
MT4 t0;
int t1;
int t2;
int t3;
int t4;
int t5;
int t6;
int t7;
t0 = new MT4();
t1 = 1;
t2 = 2;
t3 = 3;
t4 = 4;
t5 = 5;
t6 = 6;
t7 = t0.Start(t1, t2, t3, t4, t5, t6);
System.out.println(t7);
}
}
class MT4 {
public int Start(int p1, int p2, int p3, int p4, int p5, int p6) {
int aux;
System.out.println(p1);
System.out.println(p2);
System.out.println(p3);
System.out.println(p4);
System.out.println(p5);
System.out.println(p6);
aux = this.Change(p6, p5, p4, p3, p2, p1);
return aux;
}
public int Change(int p1, int p2, int p3, int p4, int p5, int p6) {
int t0;
System.out.println(p1);
System.out.println(p2);
System.out.println(p3);
System.out.println(p4);
System.out.println(p5);
System.out.println(p6);
t0 = 0;
return t0;
}
}
