import syntaxtree.*;
import visitor.*;

/**
 * P1 -- BuritoJava Data-Flow Checker
 *
 * Entry point for Assignment 1: Reaching-Definitions / Definite-Assignment
 * analysis over BuritoJava programs.
 *
 * Usage:
 *   java P1 < Program.java
 *
 * Exactly one of the following lines is printed to stdout:
 *   "No issue with variables."
 *   "Final variable being assigned."
 *   "Uninitialized variable found."
 *
 * Build pipeline (run once before compiling P1):
 *   java -jar jtb132.jar buritojava.jj
 *   java -cp javacc-7.0.13.jar org.javacc.parser.Main jtb.out.jj
 *   javac P1.java
 */
public class P1 {

    public static void main(String[] args) {
        try {
            // 1. Construct the generated parser; it reads from System.in.
            new BuritoJavaParser(System.in);

            // 2. Parse the input and build the JTB Abstract Syntax Tree.
            Goal root = BuritoJavaParser.Goal();

            // 3. Run the data-flow visitor over the AST.
            //    A fresh, empty state is passed as the initial IN for the root.
            //    Any violation causes an immediate System.exit(0) inside the visitor.
            DataFlowVariableVisitor visitor = new DataFlowVariableVisitor();
            root.accept(visitor, DataFlowState.createEmpty());

            // 4. No violation found on any path.
            System.out.println("No issue with variables.");

        } catch (ParseException e) {
            // The input is syntactically invalid BuritoJava; not a semantic error.
            System.err.println("Parse error: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Internal error: " + e.getMessage());
            System.exit(1);
        }
    }
}
