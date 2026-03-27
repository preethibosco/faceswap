import syntaxtree.*;
import visitor.*;
public class P1 {
     public static void main(String [] args) {
         {
        try {
            // 1. Initialize the generated parser reading from standard input
            BuritoJavaParser parser = new BuritoJavaParser(System.in);
            
            // 2. Build the Abstract Syntax Tree (AST)
            Goal root = BuritoJavaParser.Goal();
            
            // 3. Initialize the starting IN state for Data-Flow Analysis.
            // In a functional data-flow model, we start with empty sets at the root.
            // If we are tracking both 'final' and 'initialized' variables, 
            // we will pass a wrapper object containing both sets. 
            // let's assume a wrapper class called 'DataFlowState'.
            DataFlowState initialInState = DataFlowState.createEmpty();
            
            // 4. Initialize your new Data-Flow Visitor
            // It implements GJDepthFirst<DataFlowState, DataFlowState>
            DataFlowVariableVisitor visitor = new DataFlowVariableVisitor();
            
            // 5. Execute the Data-Flow Pass
            // The visitor traverses the tree, computes equations, and returns the final OUT state.
            // We don't need to capture the returned OUT state at the root level, 
            // as any semantic errors will have already triggered System.exit(0).
            root.accept(visitor, initialInState);
            
            // 6. Success Condition
            System.out.println("No issue with variables.");
            
        } catch (ParseException e) {
            System.err.println("Syntax Error: The input is not valid BuritoJava.");
            System.exit(1); 
        } catch (Exception e) {
            System.err.println("Compiler Error: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
     }
 } 