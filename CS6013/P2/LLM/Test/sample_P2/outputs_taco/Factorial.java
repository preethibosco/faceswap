class Factorial{
public static void main(String[] a){
Fac _temp0;
int _temp1;
int _temp2;

_temp0 = new Fac();
_temp1 = 10;
_temp2 = _temp0.ComputeFac(_temp1);
System.out.println(_temp2);
}
}

class Fac{
public int ComputeFac(int num){
int num_aux;
int ONE;
boolean _temp3;
int _temp4;
int _temp5;
int _temp6;

ONE = 1;
_temp3 = num < ONE;
if(_temp3){
num_aux = ONE;
}else{
_temp4 = 1;
_temp5 = num - _temp4;
_temp6 = this.ComputeFac(_temp5);
num_aux = num * _temp6;
}
return num_aux;
}

}