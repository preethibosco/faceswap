class BinarySearch {
public static void main(String[] a) {
BS t0;
int t1;
int t2;
t0 = new BS();
t1 = 20;
t2 = t0.Start(t1);
System.out.println(t2);
}
}
class BS {
int[] number;
int size;
public int Start(int sz) {
int aux01;
int aux02;
int t0;
boolean t1;
int t2;
int t3;
int t4;
boolean t5;
int t6;
int t7;
int t8;
boolean t9;
int t10;
int t11;
int t12;
boolean t13;
int t14;
int t15;
int t16;
boolean t17;
int t18;
int t19;
int t20;
boolean t21;
int t22;
int t23;
int t24;
boolean t25;
int t26;
int t27;
int t28;
boolean t29;
int t30;
int t31;
int t32;
aux01 = this.Init(sz);
aux02 = this.Print();
t0 = 8;
t1 = this.Search(t0);
if (t1)
{
t2 = 1;
System.out.println(t2);
}
else
{
t3 = 0;
System.out.println(t3);
}
t4 = 19;
t5 = this.Search(t4);
if (t5)
{
t6 = 1;
System.out.println(t6);
}
else
{
t7 = 0;
System.out.println(t7);
}
t8 = 20;
t9 = this.Search(t8);
if (t9)
{
t10 = 1;
System.out.println(t10);
}
else
{
t11 = 0;
System.out.println(t11);
}
t12 = 21;
t13 = this.Search(t12);
if (t13)
{
t14 = 1;
System.out.println(t14);
}
else
{
t15 = 0;
System.out.println(t15);
}
t16 = 37;
t17 = this.Search(t16);
if (t17)
{
t18 = 1;
System.out.println(t18);
}
else
{
t19 = 0;
System.out.println(t19);
}
t20 = 38;
t21 = this.Search(t20);
if (t21)
{
t22 = 1;
System.out.println(t22);
}
else
{
t23 = 0;
System.out.println(t23);
}
t24 = 39;
t25 = this.Search(t24);
if (t25)
{
t26 = 1;
System.out.println(t26);
}
else
{
t27 = 0;
System.out.println(t27);
}
t28 = 50;
t29 = this.Search(t28);
if (t29)
{
t30 = 1;
System.out.println(t30);
}
else
{
t31 = 0;
System.out.println(t31);
}
t32 = 999;
return t32;
}
public boolean Search(int num) {
boolean bs01;
int right;
int left;
boolean var_cont;
int medium;
int aux01;
int nt;
int t0;
boolean t1;
int t2;
int t3;
boolean t4;
boolean t5;
int t6;
int t7;
boolean t8;
boolean t9;
boolean t10;
boolean t11;
boolean t12;
int t13;
boolean t14;
boolean t15;
boolean t16;
t0 = 0;
aux01 = t0;
t1 = false;
bs01 = t1;
right = number.length;
t2 = 1;
right = right - t2;
t3 = 0;
left = t3;
t4 = true;
var_cont = t4;
while (var_cont)
{
medium = left + right;
medium = this.Div(medium);
aux01 = number[medium];
t5 = num < aux01;
if (t5)
{
t6 = 1;
right = medium - t6;
}
else
{
t7 = 1;
left = medium + t7;
}
t8 = this.Compare(aux01, num);
if (t8)
{
t9 = false;
var_cont = t9;
}
else
{
t10 = true;
var_cont = t10;
}
t11 = right < left;
if (t11)
{
t12 = false;
var_cont = t12;
}
else
{
t13 = 0;
nt = t13;
}
}
t14 = this.Compare(aux01, num);
if (t14)
{
t15 = true;
bs01 = t15;
}
else
{
t16 = false;
bs01 = t16;
}
return bs01;
}
public int Div(int num) {
int count01;
int count02;
int aux03;
int t0;
int t1;
int t2;
boolean t3;
int t4;
int t5;
t0 = 0;
count01 = t0;
t1 = 0;
count02 = t1;
t2 = 1;
aux03 = num - t2;
t3 = count02 < aux03;
while (t3)
{
t4 = 1;
count01 = count01 + t4;
t5 = 2;
count02 = count02 + t5;
t3 = count02 < aux03;
}
return count01;
}
public boolean Compare(int num1, int num2) {
boolean retval;
int aux02;
boolean t0;
int t1;
boolean t2;
boolean t3;
boolean t4;
boolean t5;
boolean t6;
boolean t7;
t0 = false;
retval = t0;
t1 = 1;
aux02 = num2 + t1;
t2 = num1 < num2;
if (t2)
{
t3 = false;
retval = t3;
}
else
{
t4 = num1 < aux02;
t5 = !t4;
if (t5)
{
t6 = false;
retval = t6;
}
else
{
t7 = true;
retval = t7;
}
}
return retval;
}
public int Print() {
int j;
int t0;
boolean t1;
int t2;
int t3;
int t4;
int t5;
t0 = 1;
j = t0;
t1 = j < size;
while (t1)
{
t2 = number[j];
System.out.println(t2);
t3 = 1;
j = j + t3;
t1 = j < size;
}
t4 = 99999;
System.out.println(t4);
t5 = 0;
return t5;
}
public int Init(int sz) {
int j;
int k;
int aux02;
int aux01;
int[] t0;
int t1;
int t2;
boolean t3;
int t4;
int t5;
int t6;
int t7;
int t8;
int t9;
size = sz;
t0 = new int[sz];
number = t0;
t1 = 1;
j = t1;
t2 = 1;
k = size + t2;
t3 = j < size;
while (t3)
{
t4 = 2;
aux01 = t4 * j;
t5 = 3;
aux02 = k - t5;
t6 = aux01 + aux02;
number[j] = t6;
t7 = 1;
j = j + t7;
t8 = 1;
k = k - t8;
t3 = j < size;
}
t9 = 0;
return t9;
}
}
