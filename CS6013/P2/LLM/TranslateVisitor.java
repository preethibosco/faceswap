import syntaxtree.*;
import visitor.*;
import java.util.*;

/**
 * Translates BuritoJava AST to TACoJava output.
 * Extends GJDepthFirst<String, TranslateContext>.
 *
 * Convention:
 * - Expression visitors return a TACoJava expression string (e.g., "a + b")
 * - PrimaryExpression visitors return a simple identifier name
 * - Statement visitors return null, populating ctx.statements
 */
public class TranslateVisitor extends GJDepthFirst<String, TranslateContext> {

    private Map<String, Map<String, String>> methodReturnTypes;
    private Map<String, Map<String, String>> classFieldTypes;

    // Tracks the inferred type of the last expression result
    private String lastExprType = "int";

    public TranslateVisitor(Map<String, Map<String, String>> methodReturnTypes,
                           Map<String, Map<String, String>> classFieldTypes) {
        this.methodReturnTypes = methodReturnTypes;
        this.classFieldTypes = classFieldTypes;
    }

    // ---- Helpers ----

    private String getIdName(Identifier n) {
        return n.f0.tokenImage;
    }

    private String getTypeString(Type n) {
        switch (n.f0.which) {
            case 0: return "int[]";
            case 1: return "boolean";
            case 2: return "int";
            case 3: return ((Identifier) n.f0.choice).f0.tokenImage;
            default: return "int";
        }
    }

    /** Ensure an expression result is a simple identifier; if not, assign to temp */
    private String ensureId(String exprResult, TranslateContext ctx, String type) {
        if (exprResult != null && isSimpleIdentifier(exprResult)) {
            return exprResult;
        }
        // Use class name for "this"
        if ("this".equals(exprResult) && ctx.getCurrentClassName() != null) {
            type = ctx.getCurrentClassName();
        }
        String temp = ctx.newTemp(type);
        ctx.addStmt(temp + " = " + exprResult + ";");
        return temp;
    }

    private boolean isSimpleIdentifier(String s) {
        if (s == null || s.isEmpty()) return false;
        if (s.equals("this") || s.equals("true") || s.equals("false") || s.equals("new")) return false;
        if (!Character.isJavaIdentifierStart(s.charAt(0))) return false;
        for (int i = 1; i < s.length(); i++) {
            if (!Character.isJavaIdentifierPart(s.charAt(i))) return false;
        }
        return true;
    }

    /** Check if string is valid as a TACoJava PrimaryExpression (includes this, true, false, identifiers) */
    private boolean isPrimaryExpr(String s) {
        if (s == null || s.isEmpty()) return false;
        if (s.equals("this") || s.equals("true") || s.equals("false")) return true;
        return isSimpleIdentifier(s);
    }

    /** Flatten an Expression node to a simple identifier */
    private String flattenExprToId(Expression expr, TranslateContext ctx, String type) {
        String result = expr.accept(this, ctx);
        return ensureId(result, ctx, type);
    }

    /** Emit all declarations then statements for a method/main body */
    private void emitBody(TranslateContext ctx) {
        for (String decl : ctx.getVarDeclarations()) {
            System.out.println(decl);
        }
        for (String decl : ctx.getTempDeclarations()) {
            System.out.println(decl);
        }
        for (String stmt : ctx.getStatements()) {
            System.out.println(stmt);
        }
    }

    // ---- Structural Visitors ----

    @Override
    public String visit(Goal n, TranslateContext argu) {
        n.f0.accept(this, argu);
        if (n.f1.present()) {
            for (Enumeration<Node> e = n.f1.elements(); e.hasMoreElements(); ) {
                e.nextElement().accept(this, argu);
            }
        }
        return null;
    }

    @Override
    public String visit(MainClass n, TranslateContext argu) {
        String className = getIdName(n.f1);
        String argName = getIdName(n.f11);

        TranslateContext ctx = new TranslateContext(methodReturnTypes, classFieldTypes);

        // Visit the PrintStatement - this will flatten expressions and populate ctx
        n.f14.accept(this, ctx);

        System.out.println("class " + className + " {");
        System.out.println("public static void main(String[] " + argName + ") {");
        emitBody(ctx);
        System.out.println("}");
        System.out.println("}");

        return null;
    }

    @Override
    public String visit(TypeDeclaration n, TranslateContext argu) {
        n.f0.accept(this, argu);
        return null;
    }

    @Override
    public String visit(ClassDeclaration n, TranslateContext argu) {
        String className = getIdName(n.f1);
        System.out.println("class " + className + " {");

        // Fields (SimpleVarDeclaration -> TACoJava VarDeclaration)
        if (n.f3.present()) {
            for (Enumeration<Node> e = n.f3.elements(); e.hasMoreElements(); ) {
                SimpleVarDeclaration svd = (SimpleVarDeclaration) e.nextElement();
                String type = getTypeString(svd.f0);
                String name = getIdName(svd.f1);
                System.out.println(type + " " + name + ";");
            }
        }

        // Methods
        if (n.f4.present()) {
            TranslateContext classCtx = new TranslateContext(methodReturnTypes, classFieldTypes);
            for (Enumeration<Node> e = n.f4.elements(); e.hasMoreElements(); ) {
                MethodDeclaration md = (MethodDeclaration) e.nextElement();
                visitMethodDeclaration(md, className);
            }
        }

        System.out.println("}");
        return null;
    }

    @Override
    public String visit(ClassExtendsDeclaration n, TranslateContext argu) {
        String className = getIdName(n.f1);
        String parentName = getIdName(n.f3);
        System.out.println("class " + className + " extends " + parentName + " {");

        // Fields
        if (n.f5.present()) {
            for (Enumeration<Node> e = n.f5.elements(); e.hasMoreElements(); ) {
                SimpleVarDeclaration svd = (SimpleVarDeclaration) e.nextElement();
                String type = getTypeString(svd.f0);
                String name = getIdName(svd.f1);
                System.out.println(type + " " + name + ";");
            }
        }

        // Methods
        if (n.f6.present()) {
            for (Enumeration<Node> e = n.f6.elements(); e.hasMoreElements(); ) {
                MethodDeclaration md = (MethodDeclaration) e.nextElement();
                visitMethodDeclaration(md, className);
            }
        }

        System.out.println("}");
        return null;
    }

    private void visitMethodDeclaration(MethodDeclaration n, String className) {
        String retType = getTypeString(n.f1);
        String methodName = getIdName(n.f2);

        TranslateContext ctx = new TranslateContext(methodReturnTypes, classFieldTypes)
                                    .newMethodContext(className);

        // Build parameter string
        String params = "";
        if (n.f4.present()) {
            FormalParameterList fpl = (FormalParameterList) n.f4.node;
            params = getTypeString(fpl.f0.f0) + " " + getIdName(fpl.f0.f1);
            if (fpl.f1.present()) {
                for (Enumeration<Node> e = fpl.f1.elements(); e.hasMoreElements(); ) {
                    FormalParameterRest fpr = (FormalParameterRest) e.nextElement();
                    params += ", " + getTypeString(fpr.f1.f0) + " " + getIdName(fpr.f1.f1);
                }
            }
        }

        // Process var declarations
        if (n.f7.present()) {
            for (Enumeration<Node> e = n.f7.elements(); e.hasMoreElements(); ) {
                VarDeclaration vd = (VarDeclaration) e.nextElement();
                if (vd.f0.which == 0) {
                    // SimpleVarDeclaration
                    SimpleVarDeclaration svd = (SimpleVarDeclaration) vd.f0.choice;
                    ctx.addVarDecl(getTypeString(svd.f0) + " " + getIdName(svd.f1) + ";");
                } else {
                    // FinalVarDeclaration -> split into decl + assignment
                    FinalVarDeclaration fvd = (FinalVarDeclaration) vd.f0.choice;
                    String type = getTypeString(fvd.f1);
                    String name = getIdName(fvd.f2);
                    ctx.addVarDecl(type + " " + name + ";");
                    // Flatten the expression
                    String exprResult = fvd.f4.accept(this, ctx);
                    ctx.addStmt(name + " = " + exprResult + ";");
                }
            }
        }

        // Process statements
        if (n.f8.present()) {
            for (Enumeration<Node> e = n.f8.elements(); e.hasMoreElements(); ) {
                e.nextElement().accept(this, ctx);
            }
        }

        // Process return expression - must be an Identifier in TACoJava
        String retId = flattenExprToId(n.f10, ctx, retType);

        // Output the method
        System.out.println("public " + retType + " " + methodName + "(" + params + ") {");
        emitBody(ctx);
        System.out.println("return " + retId + ";");
        System.out.println("}");
    }

    // ---- Statement Visitors ----

    @Override
    public String visit(Statement n, TranslateContext argu) {
        n.f0.accept(this, argu);
        return null;
    }

    @Override
    public String visit(Block n, TranslateContext argu) {
        // In TACoJava, we flatten blocks - just visit each statement
        if (n.f1.present()) {
            for (Enumeration<Node> e = n.f1.elements(); e.hasMoreElements(); ) {
                e.nextElement().accept(this, argu);
            }
        }
        return null;
    }

    @Override
    public String visit(AssignmentStatement n, TranslateContext argu) {
        String lhs = getIdName(n.f0);
        String rhs = n.f2.accept(this, argu);
        argu.addStmt(lhs + " = " + rhs + ";");
        return null;
    }

    @Override
    public String visit(ArrayAssignmentStatement n, TranslateContext argu) {
        // BuritoJava: Id [ Expression ] = Expression ;
        // TACoJava:   Id [ Identifier ] = Identifier ;
        String arrName = getIdName(n.f0);
        String idxId = flattenExprToId(n.f2, argu, "int");
        String valId = flattenExprToId(n.f5, argu, "int");
        argu.addStmt(arrName + "[" + idxId + "] = " + valId + ";");
        return null;
    }

    @Override
    public String visit(FieldAssignmentStatement n, TranslateContext argu) {
        // BuritoJava: Expression . Identifier = Expression ;
        // TACoJava:   Identifier . Identifier = Identifier ;
        String objId = flattenExprToId(n.f0, argu, argu.getCurrentClassName() != null ? argu.getCurrentClassName() : "int");
        String fieldName = getIdName(n.f2);
        String valId = flattenExprToId(n.f4, argu, "int");
        argu.addStmt(objId + "." + fieldName + " = " + valId + ";");
        return null;
    }

    @Override
    public String visit(IfStatement n, TranslateContext argu) {
        // BuritoJava: if ( Expression ) Statement else Statement
        // TACoJava:   if ( Identifier ) Statement else Statement
        String condId = flattenExprToId(n.f2, argu, "boolean");
        argu.addStmt("if (" + condId + ")");
        // Then branch
        argu.addStmt("{");
        n.f4.accept(this, argu);
        argu.addStmt("}");
        argu.addStmt("else");
        argu.addStmt("{");
        n.f6.accept(this, argu);
        argu.addStmt("}");
        return null;
    }

    @Override
    public String visit(WhileStatement n, TranslateContext argu) {
        // BuritoJava: while ( Expression ) Statement
        // TACoJava:   while ( Identifier ) Statement
        // Need to re-evaluate condition each iteration
        int mark = argu.mark();
        String condId = flattenExprToId(n.f2, argu, "boolean");
        List<String> condStmts = argu.since(mark);
        // The condition computation statements are already added
        argu.addStmt("while (" + condId + ")");
        argu.addStmt("{");
        n.f4.accept(this, argu);
        // Re-evaluate condition at end of loop body
        for (String s : condStmts) {
            argu.addStmt(s);
        }
        argu.addStmt("}");
        return null;
    }

    @Override
    public String visit(ForStatement n, TranslateContext argu) {
        // BuritoJava: for ( Id = Expression ; Expression ; Id = Expression ) Statement
        // TACoJava:   for ( Id = Expression ; Expression ; Id = Expression ) Statement
        // All temp computations for init, condition, update go BEFORE the for.
        // Condition temp re-computation goes at end of loop body for re-evaluation.
        String initId = getIdName(n.f2);
        String initExpr = n.f4.accept(this, argu); // init temps added to main stmts

        // Condition - capture temp computation statements
        int condMark = argu.mark();
        String condExpr = n.f6.accept(this, argu);
        List<String> condStmts = new ArrayList<>(argu.since(condMark));

        // Update
        String updateId = getIdName(n.f8);
        String updateExpr = n.f10.accept(this, argu); // update temps added to main stmts

        // All temp computations (init, condition, update) are now before the for loop
        argu.addStmt("for (" + initId + " = " + initExpr + "; " + condExpr + "; " + updateId + " = " + updateExpr + ")");
        argu.addStmt("{");
        n.f12.accept(this, argu);
        // Re-evaluate condition at end of loop body
        for (String s : condStmts) {
            argu.addStmt(s);
        }
        argu.addStmt("}");
        return null;
    }

    @Override
    public String visit(PrintStatement n, TranslateContext argu) {
        // BuritoJava: println ( Expression )
        // TACoJava:   println ( Identifier )
        String id = flattenExprToId(n.f2, argu, "int");
        argu.addStmt("System.out.println(" + id + ");");
        return null;
    }

    // ---- Expression Visitors ----
    // Return a TACoJava expression string

    @Override
    public String visit(Expression n, TranslateContext argu) {
        return n.f0.accept(this, argu);
    }

    @Override
    public String visit(AndExpression n, TranslateContext argu) {
        // a & b -> if (a) { t = b; } else { t = false; }
        String aId = ensureId(n.f0.accept(this, argu), argu, "boolean");
        String bId = ensureId(n.f2.accept(this, argu), argu, "boolean");
        String temp = argu.newTemp("boolean");
        argu.addStmt("if (" + aId + ")");
        argu.addStmt("{");
        argu.addStmt(temp + " = " + bId + ";");
        argu.addStmt("}");
        argu.addStmt("else");
        argu.addStmt("{");
        argu.addStmt(temp + " = false;");
        argu.addStmt("}");
        return temp;
    }

    @Override
    public String visit(ORExpression n, TranslateContext argu) {
        // a | b -> if (a) { t = true; } else { t = b; }
        String aId = ensureId(n.f0.accept(this, argu), argu, "boolean");
        String bId = ensureId(n.f2.accept(this, argu), argu, "boolean");
        String temp = argu.newTemp("boolean");
        argu.addStmt("if (" + aId + ")");
        argu.addStmt("{");
        argu.addStmt(temp + " = true;");
        argu.addStmt("}");
        argu.addStmt("else");
        argu.addStmt("{");
        argu.addStmt(temp + " = " + bId + ";");
        argu.addStmt("}");
        return temp;
    }

    @Override
    public String visit(CompareExpression n, TranslateContext argu) {
        String left = ensureId(n.f0.accept(this, argu), argu, "int");
        String right = ensureId(n.f2.accept(this, argu), argu, "int");
        lastExprType = "boolean";
        return left + " < " + right;
    }

    @Override
    public String visit(PlusExpression n, TranslateContext argu) {
        String left = ensureId(n.f0.accept(this, argu), argu, "int");
        String right = ensureId(n.f2.accept(this, argu), argu, "int");
        lastExprType = "int";
        return left + " + " + right;
    }

    @Override
    public String visit(MinusExpression n, TranslateContext argu) {
        String left = ensureId(n.f0.accept(this, argu), argu, "int");
        String right = ensureId(n.f2.accept(this, argu), argu, "int");
        lastExprType = "int";
        return left + " - " + right;
    }

    @Override
    public String visit(TimesExpression n, TranslateContext argu) {
        String left = ensureId(n.f0.accept(this, argu), argu, "int");
        String right = ensureId(n.f2.accept(this, argu), argu, "int");
        lastExprType = "int";
        return left + " * " + right;
    }

    @Override
    public String visit(ArrayLookup n, TranslateContext argu) {
        String arr = ensureId(n.f0.accept(this, argu), argu, "int[]");
        String idx = ensureId(n.f2.accept(this, argu), argu, "int");
        lastExprType = "int";
        return arr + "[" + idx + "]";
    }

    @Override
    public String visit(ArrayLength n, TranslateContext argu) {
        String arr = ensureId(n.f0.accept(this, argu), argu, "int[]");
        lastExprType = "int";
        return arr + ".length";
    }

    @Override
    public String visit(MessageSend n, TranslateContext argu) {
        // PrimaryExpression . Identifier ( ExpressionList? )
        // Receiver must become a valid TACoJava PrimaryExpression for MessageSend
        String recv = n.f0.accept(this, argu);
        String methodName = getIdName(n.f2);

        // Flatten arguments to identifiers
        List<String> argIds = new ArrayList<>();
        if (n.f4.present()) {
            ExpressionList el = (ExpressionList) n.f4.node;
            String firstArg = flattenExprToId(el.f0, argu, "int");
            argIds.add(firstArg);
            if (el.f1.present()) {
                for (Enumeration<Node> e = el.f1.elements(); e.hasMoreElements(); ) {
                    ExpressionRest er = (ExpressionRest) e.nextElement();
                    String argId = flattenExprToId(er.f1, argu, "int");
                    argIds.add(argId);
                }
            }
        }

        String argStr = String.join(", ", argIds);

        // Infer return type for this method call
        // Try to find the receiver type and look up the method return type
        lastExprType = inferMessageSendType(recv, methodName, argu);

        return recv + "." + methodName + "(" + argStr + ")";
    }

    private String inferMessageSendType(String recv, String methodName, TranslateContext argu) {
        // Try all classes to find which one has this method
        if (methodReturnTypes != null) {
            for (Map.Entry<String, Map<String, String>> entry : methodReturnTypes.entrySet()) {
                String retType = entry.getValue().get(methodName);
                if (retType != null) return retType;
            }
        }
        return "int"; // default
    }

    // ---- PrimaryExpression Visitors ----
    // Must return a simple identifier

    @Override
    public String visit(PrimaryExpression n, TranslateContext argu) {
        return n.f0.accept(this, argu);
    }

    @Override
    public String visit(IntegerLiteral n, TranslateContext argu) {
        String temp = argu.newTemp("int");
        argu.addStmt(temp + " = " + n.f0.tokenImage + ";");
        return temp;
    }

    @Override
    public String visit(TrueLiteral n, TranslateContext argu) {
        String temp = argu.newTemp("boolean");
        argu.addStmt(temp + " = true;");
        return temp;
    }

    @Override
    public String visit(FalseLiteral n, TranslateContext argu) {
        String temp = argu.newTemp("boolean");
        argu.addStmt(temp + " = false;");
        return temp;
    }

    @Override
    public String visit(Identifier n, TranslateContext argu) {
        return n.f0.tokenImage;
    }

    @Override
    public String visit(ThisExpression n, TranslateContext argu) {
        // "this" is a valid TACoJava PrimaryExpression (used directly in MessageSend)
        // Callers needing a strict Identifier will use ensureId() to create a temp
        return "this";
    }

    @Override
    public String visit(ArrayAllocationExpression n, TranslateContext argu) {
        // new int [ Expression ] -> need identifier for size
        String sizeId = flattenExprToId(n.f3, argu, "int");
        String temp = argu.newTemp("int[]");
        argu.addStmt(temp + " = new int[" + sizeId + "];");
        return temp;
    }

    @Override
    public String visit(AllocationExpression n, TranslateContext argu) {
        // new Identifier()
        String className = getIdName(n.f1);
        String temp = argu.newTemp(className);
        argu.addStmt(temp + " = new " + className + "();");
        return temp;
    }

    @Override
    public String visit(NotExpression n, TranslateContext argu) {
        // ! ( MessageSend | PrimaryExpression )
        // TACoJava: ! Identifier
        String innerId;
        if (n.f1.which == 0) {
            // MessageSend - flatten to identifier
            String msgResult = n.f1.accept(this, argu);
            innerId = ensureId(msgResult, argu, "boolean");
        } else {
            // PrimaryExpression - ensure it's an identifier (not "this")
            innerId = ensureId(n.f1.accept(this, argu), argu, "boolean");
        }
        String temp = argu.newTemp("boolean");
        argu.addStmt(temp + " = !" + innerId + ";");
        return temp;
    }

    @Override
    public String visit(BracketExpression n, TranslateContext argu) {
        // ( Expression ) - just flatten the inner expression
        String result = n.f1.accept(this, argu);
        String type = lastExprType; // use type inferred by inner expression
        return ensureId(result, argu, type);
    }

    // We don't need to override ExpressionList/ExpressionRest since
    // MessageSend handles them directly.
}