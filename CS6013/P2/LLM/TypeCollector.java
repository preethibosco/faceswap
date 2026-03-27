import syntaxtree.*;
import visitor.*;
import java.util.*;

/**
 * First-pass visitor that collects type information:
 * - Method return types per class
 * - Field types per class
 */
public class TypeCollector extends GJVoidDepthFirst<String> {
    private Map<String, Map<String, String>> methodReturnTypes = new HashMap<>();
    private Map<String, Map<String, String>> classFieldTypes = new HashMap<>();
    private String currentClassName;

    public Map<String, Map<String, String>> getMethodReturnTypes() { return methodReturnTypes; }
    public Map<String, Map<String, String>> getClassFieldTypes() { return classFieldTypes; }

    private String getTypeString(Type n) {
        switch (n.f0.which) {
            case 0: return "int[]";       // ArrayType
            case 1: return "boolean";     // BooleanType
            case 2: return "int";         // IntegerType
            case 3: return ((Identifier) n.f0.choice).f0.tokenImage; // class name
            default: return "int";
        }
    }

    @Override
    public void visit(ClassDeclaration n, String argu) {
        currentClassName = n.f1.f0.tokenImage;
        methodReturnTypes.put(currentClassName, new HashMap<>());
        classFieldTypes.put(currentClassName, new HashMap<>());
        // Visit fields
        if (n.f3.present()) {
            for (Enumeration<Node> e = n.f3.elements(); e.hasMoreElements(); ) {
                SimpleVarDeclaration svd = (SimpleVarDeclaration) e.nextElement();
                String type = getTypeString(svd.f0);
                String name = svd.f1.f0.tokenImage;
                classFieldTypes.get(currentClassName).put(name, type);
            }
        }
        // Visit methods
        if (n.f4.present()) {
            for (Enumeration<Node> e = n.f4.elements(); e.hasMoreElements(); ) {
                ((Node) e.nextElement()).accept(this, currentClassName);
            }
        }
    }

    @Override
    public void visit(ClassExtendsDeclaration n, String argu) {
        currentClassName = n.f1.f0.tokenImage;
        String parentName = n.f3.f0.tokenImage;
        methodReturnTypes.put(currentClassName, new HashMap<>());
        classFieldTypes.put(currentClassName, new HashMap<>());
        // Inherit parent fields and methods
        if (classFieldTypes.containsKey(parentName)) {
            classFieldTypes.get(currentClassName).putAll(classFieldTypes.get(parentName));
        }
        if (methodReturnTypes.containsKey(parentName)) {
            methodReturnTypes.get(currentClassName).putAll(methodReturnTypes.get(parentName));
        }
        // Visit fields
        if (n.f5.present()) {
            for (Enumeration<Node> e = n.f5.elements(); e.hasMoreElements(); ) {
                SimpleVarDeclaration svd = (SimpleVarDeclaration) e.nextElement();
                String type = getTypeString(svd.f0);
                String name = svd.f1.f0.tokenImage;
                classFieldTypes.get(currentClassName).put(name, type);
            }
        }
        // Visit methods
        if (n.f6.present()) {
            for (Enumeration<Node> e = n.f6.elements(); e.hasMoreElements(); ) {
                ((Node) e.nextElement()).accept(this, currentClassName);
            }
        }
    }

    @Override
    public void visit(MethodDeclaration n, String argu) {
        String retType = getTypeString(n.f1);
        String methodName = n.f2.f0.tokenImage;
        if (argu != null && methodReturnTypes.containsKey(argu)) {
            methodReturnTypes.get(argu).put(methodName, retType);
        }
    }
}