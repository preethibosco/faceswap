class Main {
    public static void main(String[] args) {
        System.out.println(new OrCombos().run());
    }
}

class OrCombos {
    public int run() {
        boolean r1;
        boolean r2;
        boolean r3;
        boolean r4;
        int result;
        r1 = false | true;
        r2 = true | false;
        r3 = false | false;
        r4 = true | true;
        result = 0;
        if (r1) {
            result = result + 1;
        } else {
            result = result + 0;
        }
        if (r2) {
            result = result + 10;
        } else {
            result = result + 0;
        }
        if (r3) {
            result = result + 100;
        } else {
            result = result + 0;
        }
        if (r4) {
            result = result + 1000;
        } else {
            result = result + 0;
        }
        return result;
    }
}
