class Main {
    public static void main(String[] args) {
        System.out.println(new Logic().test());
    }
}

class Logic {
    public int test() {
        boolean a;
        boolean b;
        boolean c;
        int result;
        a = true;
        b = false;
        c = a | b;
        result = 0;
        if (c) {
            result = 1;
        } else {
            result = 0;
        }
        return result;
    }
}
