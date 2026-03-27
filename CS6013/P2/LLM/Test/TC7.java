class Main {
    public static void main(String[] args) {
        System.out.println(new Child().getValue());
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
        this.val = 42;
        return val;
    }
}
