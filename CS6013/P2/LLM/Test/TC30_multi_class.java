class Main {
    public static void main(String[] args) {
        System.out.println(new A().go());
    }
}

class A {
    public int go() {
        B b;
        C c;
        int r1;
        int r2;
        b = new B();
        c = new C();
        r1 = b.val();
        r2 = c.val();
        return r1 + r2;
    }
}

class B {
    public int val() {
        return 10;
    }
}

class C extends B {
    public int val() {
        return 20;
    }
}
