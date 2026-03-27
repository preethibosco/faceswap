import java.util.*;

public class TranslateContext {
    private int tempCounter = 0;
    private List<String> tempDeclarations = new ArrayList<>();
    private List<String> statements = new ArrayList<>();
    private List<String> varDeclarations = new ArrayList<>();

    // Type information from first pass
    private Map<String, Map<String, String>> methodReturnTypes; // className -> (methodName -> returnType)
    private Map<String, Map<String, String>> classFieldTypes;   // className -> (fieldName -> type)

    private String currentClassName;

    public TranslateContext(Map<String, Map<String, String>> methodReturnTypes,
                           Map<String, Map<String, String>> classFieldTypes) {
        this.methodReturnTypes = methodReturnTypes;
        this.classFieldTypes = classFieldTypes;
    }

    public TranslateContext newMethodContext(String className) {
        TranslateContext ctx = new TranslateContext(methodReturnTypes, classFieldTypes);
        ctx.currentClassName = className;
        return ctx;
    }

    public String newTemp(String type) {
        String name = "t" + tempCounter++;
        tempDeclarations.add(type + " " + name + ";");
        return name;
    }

    public void addStmt(String stmt) {
        statements.add(stmt);
    }

    public void addVarDecl(String decl) {
        varDeclarations.add(decl);
    }

    public int mark() {
        return statements.size();
    }

    public List<String> since(int mark) {
        return new ArrayList<>(statements.subList(mark, statements.size()));
    }

    public List<String> getTempDeclarations() { return tempDeclarations; }
    public List<String> getStatements() { return statements; }
    public List<String> getVarDeclarations() { return varDeclarations; }
    public String getCurrentClassName() { return currentClassName; }

    public String getMethodReturnType(String className, String methodName) {
        if (methodReturnTypes != null && methodReturnTypes.containsKey(className)) {
            String type = methodReturnTypes.get(className).get(methodName);
            if (type != null) return type;
        }
        return "int"; // default
    }

    public String getFieldType(String className, String fieldName) {
        if (classFieldTypes != null && classFieldTypes.containsKey(className)) {
            String type = classFieldTypes.get(className).get(fieldName);
            if (type != null) return type;
        }
        return "int"; // default
    }

    public Map<String, Map<String, String>> getMethodReturnTypes() { return methodReturnTypes; }
    public Map<String, Map<String, String>> getClassFieldTypes() { return classFieldTypes; }
}