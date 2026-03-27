class Main {
public static void main(String[] args) {
OrCombos t0;
int t1;
t0 = new OrCombos();
t1 = t0.run();
System.out.println(t1);
}
}
class OrCombos {
public int run() {
boolean r1;
boolean r2;
boolean r3;
boolean r4;
int result;
boolean t0;
boolean t1;
boolean t2;
boolean t3;
boolean t4;
boolean t5;
boolean t6;
boolean t7;
boolean t8;
boolean t9;
boolean t10;
boolean t11;
int t12;
int t13;
int t14;
int t15;
int t16;
int t17;
int t18;
int t19;
int t20;
t0 = false;
t1 = true;
if (t0)
{
t2 = true;
}
else
{
t2 = t1;
}
r1 = t2;
t3 = true;
t4 = false;
if (t3)
{
t5 = true;
}
else
{
t5 = t4;
}
r2 = t5;
t6 = false;
t7 = false;
if (t6)
{
t8 = true;
}
else
{
t8 = t7;
}
r3 = t8;
t9 = true;
t10 = true;
if (t9)
{
t11 = true;
}
else
{
t11 = t10;
}
r4 = t11;
t12 = 0;
result = t12;
if (r1)
{
t13 = 1;
result = result + t13;
}
else
{
t14 = 0;
result = result + t14;
}
if (r2)
{
t15 = 10;
result = result + t15;
}
else
{
t16 = 0;
result = result + t16;
}
if (r3)
{
t17 = 100;
result = result + t17;
}
else
{
t18 = 0;
result = result + t18;
}
if (r4)
{
t19 = 1000;
result = result + t19;
}
else
{
t20 = 0;
result = result + t20;
}
return result;
}
}
