package co.edu.unicartagena.plataforma.tree;

import java.util.List;
import java.util.function.Function;

/**
 * Dibuja un arbol en texto con conectores, para ver la jerarquia en consola:
 *
 * <pre>
 * Facultad de Ingenieria
 * ├── Ingenieria de Software
 * │   ├── Semestre I
 * │   └── Semestre II
 * └── Ingenieria Civil
 * </pre>
 *
 * <p>El dibujo es un recorrido en preorden: se imprime el nodo y luego sus hijos.
 * El prefijo que se arrastra en la recursion recuerda, para cada nivel de arriba,
 * si todavia quedan hermanos por dibujar (se pinta "│") o no (se deja en blanco).</p>
 */
public final class TreePrinter {

    private static final String BRANCH = "├── ";
    private static final String LAST_BRANCH = "└── ";
    private static final String VERTICAL = "│   ";
    private static final String SPACE = "    ";

    private TreePrinter() {
    }

    public static <T extends Identificable> String print(Tree<T> tree, Function<T, String> label) {
        if (tree.isEmpty()) {
            return "(estructura vacia)";
        }
        return print(tree.getRoot(), label);
    }

    /** Dibuja solo el subarbol que empieza en {@code start}. */
    public static <T> String print(TreeNode<T> start, Function<T, String> label) {
        StringBuilder out = new StringBuilder();
        out.append(label.apply(start.getData())).append(System.lineSeparator());
        printChildren(start, "", label, out);
        return out.toString();
    }

    private static <T> void printChildren(TreeNode<T> node, String prefix,
                                          Function<T, String> label, StringBuilder out) {
        List<TreeNode<T>> children = node.getChildren();
        for (int i = 0; i < children.size(); i++) {
            TreeNode<T> child = children.get(i);
            boolean last = i == children.size() - 1;
            out.append(prefix)
               .append(last ? LAST_BRANCH : BRANCH)
               .append(label.apply(child.getData()))
               .append(System.lineSeparator());
            printChildren(child, prefix + (last ? SPACE : VERTICAL), label, out);
        }
    }
}
