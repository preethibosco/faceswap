class BinarySearch{
public static void main(String[] a){
BS _temp0;
int _temp1;
int _temp2;

_temp0 = new BS();
_temp1 = 20;
_temp2 = _temp0.Start(_temp1);
System.out.println(_temp2);
}
}

class BS{int[] number;
int size;

public int Start(int sz){
int aux01;
int aux02;
int _temp3;
boolean _temp4;
int _temp5;
int _temp6;
int _temp7;
boolean _temp8;
int _temp9;
int _temp10;
int _temp11;
boolean _temp12;
int _temp13;
int _temp14;
int _temp15;
boolean _temp16;
int _temp17;
int _temp18;
int _temp19;
boolean _temp20;
int _temp21;
int _temp22;
int _temp23;
boolean _temp24;
int _temp25;
int _temp26;
int _temp27;
boolean _temp28;
int _temp29;
int _temp30;
int _temp31;
boolean _temp32;
int _temp33;
int _temp34;
int _temp35;

aux01 = this.Init(sz);
aux02 = this.Print();
_temp3 = 8;
_temp4 = this.Search(_temp3);
if(_temp4){
_temp5 = 1;
System.out.println(_temp5);
}else{
_temp6 = 0;
System.out.println(_temp6);
}
_temp7 = 19;
_temp8 = this.Search(_temp7);
if(_temp8){
_temp9 = 1;
System.out.println(_temp9);
}else{
_temp10 = 0;
System.out.println(_temp10);
}
_temp11 = 20;
_temp12 = this.Search(_temp11);
if(_temp12){
_temp13 = 1;
System.out.println(_temp13);
}else{
_temp14 = 0;
System.out.println(_temp14);
}
_temp15 = 21;
_temp16 = this.Search(_temp15);
if(_temp16){
_temp17 = 1;
System.out.println(_temp17);
}else{
_temp18 = 0;
System.out.println(_temp18);
}
_temp19 = 37;
_temp20 = this.Search(_temp19);
if(_temp20){
_temp21 = 1;
System.out.println(_temp21);
}else{
_temp22 = 0;
System.out.println(_temp22);
}
_temp23 = 38;
_temp24 = this.Search(_temp23);
if(_temp24){
_temp25 = 1;
System.out.println(_temp25);
}else{
_temp26 = 0;
System.out.println(_temp26);
}
_temp27 = 39;
_temp28 = this.Search(_temp27);
if(_temp28){
_temp29 = 1;
System.out.println(_temp29);
}else{
_temp30 = 0;
System.out.println(_temp30);
}
_temp31 = 50;
_temp32 = this.Search(_temp31);
if(_temp32){
_temp33 = 1;
System.out.println(_temp33);
}else{
_temp34 = 0;
System.out.println(_temp34);
}
_temp35 = 999;
return _temp35;
}

public boolean Search(int num){
boolean bs01;
int right;
int left;
boolean var_cont;
int medium;
int aux01;
int nt;
int _temp36;
boolean _temp37;
int _temp38;
int _temp39;
boolean _temp40;
boolean _temp41;
boolean _temp42;

aux01 = 0;
bs01 = false;
right = number.length;
_temp36 = 1;
right = right - _temp36;
left = 0;
var_cont = true;
while(var_cont)
{
{
medium = left + right;
medium = this.Div(medium);
aux01 = number[medium];
_temp37 = num < aux01;
if(_temp37){
_temp38 = 1;
right = medium - _temp38;
}else{
_temp39 = 1;
left = medium + _temp39;
}
_temp40 = this.Compare(aux01, num);
if(_temp40){
var_cont = false;
}else{
var_cont = true;
}
_temp41 = right < left;
if(_temp41){
var_cont = false;
}else{
nt = 0;
}
}
var_cont = var_cont;
}
_temp42 = this.Compare(aux01, num);
if(_temp42){
bs01 = true;
}else{
bs01 = false;
}
return bs01;
}

public int Div(int num){
int count01;
int count02;
int aux03;
int _temp43;
boolean _temp44;
int _temp45;
int _temp46;
boolean _temp47;

count01 = 0;
count02 = 0;
_temp43 = 1;
aux03 = num - _temp43;
_temp44 = count02 < aux03;
while(_temp44)
{
{
_temp45 = 1;
count01 = count01 + _temp45;
_temp46 = 2;
count02 = count02 + _temp46;
}
_temp47 = count02 < aux03;
_temp44 = _temp47;
}
return count01;
}

public boolean Compare(int num1, int num2){
boolean retval;
int aux02;
int _temp48;
boolean _temp49;
boolean _temp50;
boolean _temp51;

retval = false;
_temp48 = 1;
aux02 = num2 + _temp48;
_temp49 = num1 < num2;
if(_temp49){
retval = false;
}else{
_temp50 = num1 < aux02;
_temp51 = !_temp50;
if(_temp51){
retval = false;
}else{
retval = true;
}
}
return retval;
}

public int Print(){
int j;
boolean _temp52;
int _temp53;
int _temp54;
boolean _temp55;
int _temp56;
int _temp57;

j = 1;
_temp52 = j < size;
while(_temp52)
{
{
_temp53 = number[j];
System.out.println(_temp53);
_temp54 = 1;
j = j + _temp54;
}
_temp55 = j < size;
_temp52 = _temp55;
}
_temp56 = 99999;
System.out.println(_temp56);
_temp57 = 0;
return _temp57;
}

public int Init(int sz){
int j;
int k;
int aux02;
int aux01;
int _temp58;
boolean _temp59;
int _temp60;
int _temp61;
int _temp62;
int _temp63;
int _temp64;
boolean _temp65;
int _temp66;

size = sz;
number = new int[sz];
j = 1;
_temp58 = 1;
k = size + _temp58;
_temp59 = j < size;
while(_temp59)
{
{
_temp60 = 2;
aux01 = _temp60 * j;
_temp61 = 3;
aux02 = k - _temp61;
_temp62 = aux01 + aux02;
number[j] = _temp62;
_temp63 = 1;
j = j + _temp63;
_temp64 = 1;
k = k - _temp64;
}
_temp65 = j < size;
_temp59 = _temp65;
}
_temp66 = 0;
return _temp66;
}

}
