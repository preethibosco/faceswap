import syntaxtree.*;
import visitor.*;

public class P2 {
    public static void main(String[] args) {
        try {
            new BuritoJavaParser(System.in);
            Goal root = BuritoJavaParser.Goal();

            // Pass 1: Collect type information
            TypeCollector tc = new TypeCollector();
            root.accept(tc, null);

            // Pass 2: Translate to TACoJava
            TranslateVisitor tv = new TranslateVisitor(
                tc.getMethodReturnTypes(),
                tc.getClassFieldTypes()
            );
            TranslateContext ctx = new TranslateContext(
                tc.getMethodReturnTypes(),
                tc.getClassFieldTypes()
            );
            root.accept(tv, ctx);

        } catch (ParseException e) {
            System.err.println("Parse error: " + e.getMessage());
            System.exit(1);
        }
    }
}