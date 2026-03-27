import syntaxtree.*;
import visitor.*;
import java.util.*;

public class P2 {
    public static void main(String[] args) {
        try {
            new BuritoJavaParser(System.in);
            Goal goal = BuritoJavaParser.Goal();

            // first pass: gather method return types
            SymbolVisitor sv = new SymbolVisitor();
            goal.accept(sv);

            // second pass: translate
            IRVisitor ir = new IRVisitor(sv.methodTypes);
            goal.accept(ir);

            // print result
            System.out.print(ir.out);
        } catch (ParseException e) {
            System.exit(1);
        }
    }
}

/* ----- Pass 1: collect method return types per class ----- */
class SymbolVisitor extends DepthFirstVisitor {
    // className -> (methodName -> returnTypeStr)
    HashMap<String, HashMap<String, String>> methodTypes = new HashMap<>();
    private String curClass;

    static String typeStr(Type t) {
        switch (t.f0.which) {
            case 0: return "int[]";
            case 1: return "boolean";
            case 2: return "int";
            default: return ((Identifier) t.f0.choice).f0.tokenImage;
        }
    }

    public void visit(ClassDeclaration n) {
        curClass = n.f1.f0.tokenImage;
        methodTypes.put(curClass, new HashMap<>());
        n.f4.accept(this);
    }

    public void visit(ClassExtendsDeclaration n) {
        curClass = n.f1.f0.tokenImage;
        String parent = n.f3.f0.tokenImage;
        HashMap<String, String> m = new HashMap<>();
        if (methodTypes.containsKey(parent))
            m.putAll(methodTypes.get(parent));
        methodTypes.put(curClass, m);
        n.f6.accept(this);
    }

    public void visit(MethodDeclaration n) {
        String name = n.f2.f0.tokenImage;
        String ret = typeStr(n.f1);
        methodTypes.get(curClass).put(name, ret);
    }
}

/* ----- Pass 2: translate BuritoJava -> TACoJava ----- */
class IRVisitor extends DepthFirstVisitor {
    StringBuilder out = new StringBuilder();
    HashMap<String, HashMap<String, String>> methodTypes;

    private int tmpCnt;
    private ArrayList<String> decls;   // temp var declarations
    private ArrayList<String> stmts;   // accumulated statements
    private ArrayList<String> varDecls; // original var declarations
    private String className;          // current class for "this" type
    private String lastType = "int";   // inferred type of last expr

    IRVisitor(HashMap<String, HashMap<String, String>> mt) {
        this.methodTypes = mt;
    }

    // --- temp helpers ---
    private String freshTemp(String type) {
        String name = "_t" + (tmpCnt++);
        decls.add(type + " " + name + ";");
        return name;
    }

    private void emit(String s) { stmts.add(s); }

    private boolean isId(String s) {
        if (s == null || s.length() == 0) return false;
        if (s.equals("this") || s.equals("true") || s.equals("false")) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (i == 0 && !Character.isJavaIdentifierStart(c)) return false;
            if (i > 0 && !Character.isJavaIdentifierPart(c)) return false;
        }
        return true;
    }

    // force an expression string into a plain identifier
    private String toId(String expr, String type) {
        if (isId(expr)) return expr;
        if ("this".equals(expr) && className != null) type = className;
        String t = freshTemp(type);
        emit(t + " = " + expr + ";");
        return t;
    }

    private void resetBody() {
        tmpCnt = 0;
        decls = new ArrayList<>();
        stmts = new ArrayList<>();
        varDecls = new ArrayList<>();
    }

    private void flushBody() {
        for (String d : varDecls) out.append(d).append("\n");
        for (String d : decls) out.append(d).append("\n");
        for (String s : stmts) out.append(s).append("\n");
    }

    private String id(Identifier n) { return n.f0.tokenImage; }

    private String typeString(Type t) { return SymbolVisitor.typeStr(t); }

    private String lookupReturnType(String method) {
        for (HashMap<String, String> m : methodTypes.values()) {
            if (m.containsKey(method)) return m.get(method);
        }
        return "int";
    }

    // --- visit an Expression, return TACoJava expr string ---
    private String visitExpr(Expression e) {
        return exprStr(e);
    }

    // --- visit an Expression and force it into an identifier ---
    private String visitExprId(Expression e, String type) {
        return toId(exprStr(e), type);
    }

    // main expression dispatch
    private String exprStr(Expression e) {
        NodeChoice c = e.f0;
        switch (c.which) {
            case 0: return visitOR((ORExpression) c.choice);
            case 1: return visitAnd((AndExpression) c.choice);
            case 2: return visitCmp((CompareExpression) c.choice);
            case 3: return visitPlus((PlusExpression) c.choice);
            case 4: return visitMinus((MinusExpression) c.choice);
            case 5: return visitTimes((TimesExpression) c.choice);
            case 6: return visitArrLookup((ArrayLookup) c.choice);
            case 7: return visitArrLen((ArrayLength) c.choice);
            case 8: return visitMsgSend((MessageSend) c.choice);
            case 9: return visitPrim((PrimaryExpression) c.choice);
            default: return "0";
        }
    }

    // PrimaryExpression -> returns identifier (or "this" for MessageSend receiver)
    private String visitPrim(PrimaryExpression pe) {
        NodeChoice c = pe.f0;
        switch (c.which) {
            case 0: { // IntegerLiteral
                String v = ((IntegerLiteral) c.choice).f0.tokenImage;
                String t = freshTemp("int"); emit(t + " = " + v + ";"); return t;
            }
            case 1: { // true
                String t = freshTemp("boolean"); emit(t + " = true;"); return t;
            }
            case 2: { // false
                String t = freshTemp("boolean"); emit(t + " = false;"); return t;
            }
            case 3: return ((Identifier) c.choice).f0.tokenImage; // Identifier
            case 4: return "this"; // ThisExpression
            case 5: { // new int[Expression]
                ArrayAllocationExpression aa = (ArrayAllocationExpression) c.choice;
                String sz = visitExprId(aa.f3, "int");
                String t = freshTemp("int[]"); emit(t + " = new int[" + sz + "];"); return t;
            }
            case 6: { // new Identifier()
                AllocationExpression ae = (AllocationExpression) c.choice;
                String cn = id(ae.f1);
                String t = freshTemp(cn); emit(t + " = new " + cn + "();"); return t;
            }
            case 7: { // NotExpression: ! (MessageSend | PrimaryExpression)
                NotExpression ne = (NotExpression) c.choice;
                String inner;
                if (ne.f1.which == 0) {
                    inner = toId(visitMsgSend((MessageSend) ne.f1.choice), "boolean");
                } else {
                    inner = toId(visitPrim((PrimaryExpression) ne.f1.choice), "boolean");
                }
                String t = freshTemp("boolean"); emit(t + " = !" + inner + ";"); return t;
            }
            case 8: { // BracketExpression: ( Expression )
                BracketExpression be = (BracketExpression) c.choice;
                String r = exprStr(be.f1);
                return toId(r, lastType);
            }
            default: return "0";
        }
    }

    // binary ops: operands must be identifiers
    private String visitCmp(CompareExpression n) {
        String l = toId(visitPrim(n.f0), "int");
        String r = toId(visitPrim(n.f2), "int");
        lastType = "boolean"; return l + " < " + r;
    }
    private String visitPlus(PlusExpression n) {
        String l = toId(visitPrim(n.f0), "int");
        String r = toId(visitPrim(n.f2), "int");
        lastType = "int"; return l + " + " + r;
    }
    private String visitMinus(MinusExpression n) {
        String l = toId(visitPrim(n.f0), "int");
        String r = toId(visitPrim(n.f2), "int");
        lastType = "int"; return l + " - " + r;
    }
    private String visitTimes(TimesExpression n) {
        String l = toId(visitPrim(n.f0), "int");
        String r = toId(visitPrim(n.f2), "int");
        lastType = "int"; return l + " * " + r;
    }
    private String visitArrLookup(ArrayLookup n) {
        String a = toId(visitPrim(n.f0), "int[]");
        String i = toId(visitPrim(n.f2), "int");
        lastType = "int"; return a + "[" + i + "]";
    }
    private String visitArrLen(ArrayLength n) {
        String a = toId(visitPrim(n.f0), "int[]");
        lastType = "int"; return a + ".length";
    }

    // AND: no & in TACoJava, use if-else
    private String visitAnd(AndExpression n) {
        String a = toId(visitPrim(n.f0), "boolean");
        String b = toId(visitPrim(n.f2), "boolean");
        String t = freshTemp("boolean");
        emit("if(" + a + "){"); emit(t + " = " + b + ";");
        emit("}else{"); emit(t + " = false;"); emit("}");
        lastType = "boolean"; return t;
    }

    // OR: no | in TACoJava, use if-else
    private String visitOR(ORExpression n) {
        String a = toId(visitPrim(n.f0), "boolean");
        String b = toId(visitPrim(n.f2), "boolean");
        String t = freshTemp("boolean");
        emit("if(" + a + "){"); emit(t + " = true;");
        emit("}else{"); emit(t + " = " + b + ";"); emit("}");
        lastType = "boolean"; return t;
    }

    // MessageSend: PrimaryExpression . Identifier ( ExpressionList? )
    private String visitMsgSend(MessageSend n) {
        String recv = visitPrim(n.f0);  // "this" or identifier - both valid for MessageSend receiver
        String meth = id(n.f2);

        StringBuilder args = new StringBuilder();
        if (n.f4.present()) {
            ExpressionList el = (ExpressionList) n.f4.node;
            args.append(visitExprId(el.f0, "int"));
            if (el.f1.present()) {
                for (Enumeration<Node> en = el.f1.elements(); en.hasMoreElements(); ) {
                    ExpressionRest er = (ExpressionRest) en.nextElement();
                    args.append(", ").append(visitExprId(er.f1, "int"));
                }
            }
        }
        lastType = lookupReturnType(meth);
        return recv + "." + meth + "(" + args + ")";
    }

    // --- statement visitors ---
    private void visitStmt(Statement s) {
        Node choice = s.f0.choice;
        switch (s.f0.which) {
            case 0: visitBlock((Block) choice); break;
            case 1: visitAssign((AssignmentStatement) choice); break;
            case 2: visitArrAssign((ArrayAssignmentStatement) choice); break;
            case 3: visitFieldAssign((FieldAssignmentStatement) choice); break;
            case 4: visitIf((IfStatement) choice); break;
            case 5: visitWhile((WhileStatement) choice); break;
            case 6: visitFor((ForStatement) choice); break;
            case 7: visitPrint((PrintStatement) choice); break;
        }
    }

    private void visitBlock(Block b) {
        if (b.f1.present()) {
            for (Enumeration<Node> e = b.f1.elements(); e.hasMoreElements(); )
                visitStmt((Statement) e.nextElement());
        }
    }

    private void visitAssign(AssignmentStatement n) {
        String lhs = id(n.f0);
        String rhs = exprStr(n.f2);
        emit(lhs + " = " + rhs + ";");
    }

    private void visitArrAssign(ArrayAssignmentStatement n) {
        String arr = id(n.f0);
        String idx = visitExprId(n.f2, "int");
        String val = visitExprId(n.f5, "int");
        emit(arr + "[" + idx + "] = " + val + ";");
    }

    private void visitFieldAssign(FieldAssignmentStatement n) {
        String obj = visitExprId(n.f0, className != null ? className : "int");
        String fld = id(n.f2);
        String val = visitExprId(n.f4, "int");
        emit(obj + "." + fld + " = " + val + ";");
    }

    private void visitIf(IfStatement n) {
        String cond = visitExprId(n.f2, "boolean");
        emit("if(" + cond + "){");
        visitStmt(n.f4);
        emit("}else{");
        visitStmt(n.f6);
        emit("}");
    }

    private void visitWhile(WhileStatement n) {
        int mark = stmts.size();
        String cond = visitExprId(n.f2, "boolean");
        List<String> condStmts = new ArrayList<>(stmts.subList(mark, stmts.size()));
        emit("while(" + cond + "){");
        visitStmt(n.f4);
        // re-evaluate condition
        for (String s : condStmts) emit(s);
        emit("}");
    }

    private void visitFor(ForStatement n) {
        String initVar = id(n.f2);
        String initExpr = exprStr(n.f4);

        int mark = stmts.size();
        String condExpr = exprStr(n.f6);
        List<String> condStmts = new ArrayList<>(stmts.subList(mark, stmts.size()));

        String updVar = id(n.f8);
        String updExpr = exprStr(n.f10);

        emit("for(" + initVar + " = " + initExpr + "; " + condExpr + "; " + updVar + " = " + updExpr + "){");
        visitStmt(n.f12);
        for (String s : condStmts) emit(s);
        emit("}");
    }

    private void visitPrint(PrintStatement n) {
        String v = visitExprId(n.f2, "int");
        emit("System.out.println(" + v + ");");
    }

    // --- structural visitors (using DepthFirstVisitor overrides) ---

    public void visit(Goal n) {
        n.f0.accept(this);
        n.f1.accept(this);
    }

    public void visit(MainClass n) {
        String cn = id(n.f1);
        String arg = id(n.f11);
        resetBody();
        visitPrint(n.f14);
        out.append("class " + cn + "{\n");
        out.append("public static void main(String[] " + arg + "){\n");
        flushBody();
        out.append("}\n}\n");
    }

    public void visit(ClassDeclaration n) {
        className = id(n.f1);
        out.append("class " + className + "{\n");
        // fields
        if (n.f3.present()) {
            for (Enumeration<Node> e = n.f3.elements(); e.hasMoreElements(); ) {
                SimpleVarDeclaration sv = (SimpleVarDeclaration) e.nextElement();
                out.append(typeString(sv.f0) + " " + id(sv.f1) + ";\n");
            }
        }
        // methods
        if (n.f4.present()) {
            for (Enumeration<Node> e = n.f4.elements(); e.hasMoreElements(); )
                visitMethod((MethodDeclaration) e.nextElement());
        }
        out.append("}\n");
    }

    public void visit(ClassExtendsDeclaration n) {
        className = id(n.f1);
        String parent = id(n.f3);
        out.append("class " + className + " extends " + parent + "{\n");
        if (n.f5.present()) {
            for (Enumeration<Node> e = n.f5.elements(); e.hasMoreElements(); ) {
                SimpleVarDeclaration sv = (SimpleVarDeclaration) e.nextElement();
                out.append(typeString(sv.f0) + " " + id(sv.f1) + ";\n");
            }
        }
        if (n.f6.present()) {
            for (Enumeration<Node> e = n.f6.elements(); e.hasMoreElements(); )
                visitMethod((MethodDeclaration) e.nextElement());
        }
        out.append("}\n");
    }

    private void visitMethod(MethodDeclaration n) {
        String retType = typeString(n.f1);
        String name = id(n.f2);

        // build param string
        StringBuilder params = new StringBuilder();
        if (n.f4.present()) {
            FormalParameterList fpl = (FormalParameterList) n.f4.node;
            params.append(typeString(fpl.f0.f0)).append(" ").append(id(fpl.f0.f1));
            if (fpl.f1.present()) {
                for (Enumeration<Node> e = fpl.f1.elements(); e.hasMoreElements(); ) {
                    FormalParameterRest r = (FormalParameterRest) e.nextElement();
                    params.append(", ").append(typeString(r.f1.f0)).append(" ").append(id(r.f1.f1));
                }
            }
        }

        resetBody();

        // process var declarations
        if (n.f7.present()) {
            for (Enumeration<Node> e = n.f7.elements(); e.hasMoreElements(); ) {
                VarDeclaration vd = (VarDeclaration) e.nextElement();
                if (vd.f0.which == 0) {
                    // simple
                    SimpleVarDeclaration sv = (SimpleVarDeclaration) vd.f0.choice;
                    varDecls.add(typeString(sv.f0) + " " + id(sv.f1) + ";");
                } else {
                    // final -> split
                    FinalVarDeclaration fv = (FinalVarDeclaration) vd.f0.choice;
                    String tp = typeString(fv.f1);
                    String nm = id(fv.f2);
                    varDecls.add(tp + " " + nm + ";");
                    String val = exprStr(fv.f4);
                    emit(nm + " = " + val + ";");
                }
            }
        }

        // process statements
        if (n.f8.present()) {
            for (Enumeration<Node> e = n.f8.elements(); e.hasMoreElements(); )
                visitStmt((Statement) e.nextElement());
        }

        // return must be identifier
        String retId = visitExprId(n.f10, retType);

        out.append("public " + retType + " " + name + "(" + params + "){\n");
        flushBody();
        out.append("return " + retId + ";\n");
        out.append("}\n");
    }
}
