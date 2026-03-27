class MoreThan4{
public static void main(String[] a){
MT4 _temp0;
int _temp1;
int _temp2;
int _temp3;
int _temp4;
int _temp5;
int _temp6;
int _temp7;

_temp0 = new MT4();
_temp1 = 1;
_temp2 = 2;
_temp3 = 3;
_temp4 = 4;
_temp5 = 5;
_temp6 = 6;
_temp7 = _temp0.Start(_temp1, _temp2, _temp3, _temp4, _temp5, _temp6);
System.out.println(_temp7);
}
}

class MT4{
public int Start(int p1, int p2, int p3, int p4, int p5, int p6){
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

public int Change(int p1, int p2, int p3, int p4, int p5, int p6){
int _temp8;

System.out.println(p1);
System.out.println(p2);
System.out.println(p3);
System.out.println(p4);
System.out.println(p5);
System.out.println(p6);
_temp8 = 0;
return _temp8;
}

}
