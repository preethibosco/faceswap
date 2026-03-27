P2: BuritoJava to TACoJava Translator
=====================================

Usage
-----
  java P2 < input.java > output.java

Reads a BuritoJava program from stdin and writes the equivalent TACoJava
(three-address code) program to stdout.

Build
-----
  java -jar jtb132.jar buritojava.jj
  java -cp javacc-7.0.13.jar org.javacc.parser.Main jtb.out.jj
  javac P2.java

Files
-----
  P2.java                - Entry point. Parses stdin, runs two visitor passes,
                           outputs TACoJava to stdout.
  TranslateVisitor.java  - Main visitor (Pass 2). Walks BuritoJava AST and
                           emits TACoJava code with flattened expressions.
  TypeCollector.java     - First-pass visitor (Pass 1). Collects method return
                           types and class field types per class for type
                           inference of temporary variables.
  TranslateContext.java  - Per-method/main context. Holds temp counter, temp
                           declarations, statement accumulator, and type maps.
  buritojava.jj          - BuritoJava grammar (input language).
  tacojava.jj            - TACoJava grammar (output language).
  jtb132.jar             - JTB (Java Tree Builder) for generating AST classes.
  javacc-7.0.13.jar      - JavaCC parser generator.
  Proompt.log            - Log of all prompts used during development.

Generated directories (from JTB/JavaCC):
  syntaxtree/            - AST node classes for BuritoJava.
  visitor/               - Visitor interfaces and base classes.

Verification:
  tacoverify/            - TACoJava parser built from tacojava.jj, used to
                           verify translator output is valid TACoJava.
  Test/                  - Test programs (TC1-TC12) with translated outputs.

Translation Rules
-----------------
BuritoJava -> TACoJava key transformations:

1. Expression flattening
   All expression operands become simple identifiers via temporary variables.
   Example: System.out.println(a + b * c)
   Becomes: int t0; t0 = b * c;
            int t1; t1 = a + t0;
            System.out.println(t1);

2. final removal
   "final Type x = expr;" splits into declaration "Type x;" and assignment
   "x = flattenedExpr;".

3. AND/OR elimination (not in TACoJava)
   a & b -> boolean t; if(a) { t = b; } else { t = false; }
   a | b -> boolean t; if(a) { t = true; } else { t = b; }

4. return flattening
   "return expr;" becomes "return id;" where id holds the flattened result.

5. print/if/while conditions
   Argument or condition expression flattened to a single identifier.

6. this handling
   "this" is assigned to a temp variable since TACoJava requires Identifier
   tokens (not ThisExpression) in binary ops and field assignments.

7. Array/field assignments
   All index and value slots flattened to identifiers.
   BuritoJava: arr[expr1] = expr2;
   TACoJava:   arr[id1] = id2;

8. BracketExpression removal
   (expr) flattened: inner expression result assigned to temp if needed.

9. While/For loop conditions
   Condition temp computations emitted before the loop and re-emitted at
   the end of the loop body for correct re-evaluation each iteration.

Architecture
------------
Two-pass visitor design:

  Pass 1 - TypeCollector (extends GJVoidDepthFirst)
    Traverses class and method declarations to build:
    - className -> {methodName -> returnType}
    - className -> {fieldName -> type}
    Used by Pass 2 to declare temp variables with correct types.

  Pass 2 - TranslateVisitor (extends GJDepthFirst<String, TranslateContext>)
    Convention:
    - Expression visitors return a TACoJava expression string (e.g. "a + b")
    - PrimaryExpression visitors return a simple identifier name
    - Statement visitors return null and populate the context
    Each method/main body gets a fresh TranslateContext. After visiting all
    nodes, declarations are emitted first, then temp declarations, then
    statements.

Grammar Diff: BuritoJava vs TACoJava (19 Nuances)
--------------------------------------------------
Ref: https://www.cse.iitm.ac.in/~krishna/cs6013/buritojava.html
     https://www.cse.iitm.ac.in/~krishna/cs6013/tacojava.html

  #   BuritoJava                          TACoJava
  1.  AND token "&"                       Removed (no & token)
  2.  OR token "|"                        Removed (no | token)
  3.  TIMES token "*" (named)             Anonymous inline (still works)
  4.  FINAL token "final"                 Removed
  5.  MainClass: PrintStatement only      MainClass: VarDecl* + Statement*
  6.  VarDecl: Simple | Final             VarDecl: Type Id ; only
  7.  return Expression                   return Identifier
  8.  BinOps: PrimExpr op PrimExpr        BinOps: Identifier op Identifier
  9.  ArrayAssign: Id[Expr] = Expr        ArrayAssign: Id[Id] = Id
  10. FieldAssign: Expr.Id = Expr         FieldAssign: Id.Id = Id
  11. if(Expression), while(Expression)   if(Identifier), while(Identifier)
  12. println(Expression)                 println(Identifier)
  13. (no FieldRead)                      FieldRead: Identifier.Identifier
  14. Not: !(MsgSend|PrimExpr)            Not: !Identifier
  15. BracketExpression: (Expression)      Removed entirely
  16. ExprList: Expr, Expr, ...           ArgList: Id, Id, ...
  17. ArrayAlloc: new int[Expression]     ArrayAlloc: new int[Identifier]
  18. ArrayLookup: PrimExpr[PrimExpr]     ArrayLookup: Id[Id]
  19. ArrayLength: PrimExpr.length        ArrayLength: Id.length

Test Results
------------
All 25 tests produce valid TACoJava and semantically equivalent output:

  TC1  - Simple literal print                         -> 42
  TC2  - Methods, final, for-loop, AND operator       -> 90
  TC3  - Fields, arrays, this, field assignment        -> 230
  TC4  - OR operator, boolean logic                    -> 1
  TC5  - While loop                                    -> 45
  TC6  - Nested expressions with brackets              -> 35
  TC7  - Inheritance                                   -> 42
  TC8  - Array operations, array.length                -> 150
  TC9  - NOT expression                                -> 2
  TC10 - Recursion with this.method()                  -> 3628800
  TC11 - Chained method calls, type inference          -> 99
  TC12 - NOT MessageSend                               -> 1

  --- Targeted nuance tests ---
  TC13_and              - Basic AND (true & true)             -> 1
  TC14_or               - Basic OR (false | true)             -> 10
  TC15_and_or_nested    - Nested (a & c) | b                  -> 100
  TC16_and_shortcircuit - AND truth table (F&T,T&F,T&T,F&F)  -> 100
  TC17_or_combinations  - OR truth table (F|T,T|F,F|F,T|T)   -> 1011
  TC18_and_with_method  - AND with method call results        -> 77
  TC19_field_read       - Field read via getter               -> 30
  TC20_compare_complex  - Compare in if condition             -> 1
  TC21_not_method       - NOT on method call !(c.check(10))   -> 42
  TC22_array_alloc_expr - Array allocation with id size       -> 100
  TC23_final_complex    - Multiple final with expr init       -> 30
  TC24_while_complex    - While with compare condition        -> 10
  TC25_bracket_expr     - Bracket removal (a+b)*c             -> 25

Changelog
---------
1. Initial implementation
   - Created P2.java, TranslateVisitor.java, TypeCollector.java,
     TranslateContext.java.
   - Expression flattening with temp variables (t0, t1, ...).
   - AND/OR elimination via if-else.
   - final removal, return/print/condition flattening.

2. For-loop fix
   - Moved update temp computations (e.g. t2 = 1) from inside the loop
     body to before the for statement. Semantically correct and cleaner.

3. this handling fix
   - isSimpleIdentifier() now rejects "this", "true", "false" since they
     are not Identifier tokens in TACoJava grammar.
   - visit(ThisExpression) always creates a temp: ClassName tN; tN = this;
   - Fixes FieldAssignmentStatement where TACoJava requires
     Identifier.Identifier = Identifier (not this.field = val).

4. Type inference fix
   - Added lastExprType tracking so BracketExpression uses the correct
     type when wrapping MessageSend results (e.g. Helper instead of int).
   - MessageSend visitor infers return type from TypeCollector maps.
   - All expression visitors set lastExprType (boolean for compare,
     int for arithmetic, etc.).
