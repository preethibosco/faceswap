import syntaxtree.*;
import visitor.*;

public class TacoCheck {
    public static void main(String[] args) {
        try {
            new TACoJavaParser(System.in);
            Goal root = TACoJavaParser.Goal();
            System.out.println("Valid TACoJava");
        } catch (ParseException e) {
            System.err.println("INVALID TACoJava: " + e.getMessage());
            System.exit(1);
        }
    }
}
