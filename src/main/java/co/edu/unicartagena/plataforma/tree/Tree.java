package co.edu.unicartagena.plataforma.tree;

import java.util.Optional;

/**
 * Arbol general: cada nodo puede tener cualquier cantidad de hijos.
 *
 * <p>Se eligio un arbol general, y no uno binario, porque la jerarquia academica
 * no tiene un limite de dos: una facultad tiene varios programas y un semestre
 * varias asignaturas. Tampoco es un arbol de busqueda: la posicion de un nodo la
 * decide su padre (a que semestre pertenece), no una regla de orden.</p>
 *
 * @param <T> tipo de dato; debe tener un codigo unico para poder buscarlo
 */
public class Tree<T extends Identificable> {

    private TreeNode<T> root;
    private int size;

    public Tree() {
    }

    public Tree(T rootData) {
        setRoot(rootData);
    }

    /** Crea la raiz. Solo se permite cuando el arbol esta vacio. */
    public TreeNode<T> setRoot(T data) {
        if (root != null) {
            throw new IllegalStateException("El arbol ya tiene raiz: " + root.getData());
        }
        root = new TreeNode<>(data);
        size = 1;
        return root;
    }

    public TreeNode<T> getRoot() {
        return root;
    }

    public boolean isEmpty() {
        return root == null;
    }

    /** Cantidad total de nodos. */
    public int size() {
        return size;
    }

    /**
     * Inserta {@code data} como hijo del nodo cuyo codigo es {@code parentCode}.
     *
     * <p>En un arbol general la posicion no se calcula: la indica el padre. Por
     * eso primero se busca el padre y luego se enlaza el nuevo nodo al final de
     * su lista de hijos.</p>
     *
     * @throws IllegalArgumentException si el padre no existe o el codigo ya esta usado
     */
    public TreeNode<T> insert(String parentCode, T data) {
        TreeNode<T> parent = find(parentCode)
                .orElseThrow(() -> new IllegalArgumentException("No existe el elemento padre " + parentCode));
        if (contains(data.getCodigo())) {
            throw new IllegalArgumentException("Ya existe un elemento con el codigo " + data.getCodigo());
        }
        TreeNode<T> node = new TreeNode<>(data);
        parent.addChild(node);
        size++;
        return node;
    }

    /**
     * Busca un nodo por codigo con un recorrido en profundidad desde la raiz.
     * En el peor caso visita todos los nodos: O(n).
     */
    public Optional<TreeNode<T>> find(String code) {
        if (root == null || code == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(find(root, code.trim()));
    }

    private TreeNode<T> find(TreeNode<T> node, String code) {
        if (node.getData().getCodigo().equalsIgnoreCase(code)) {
            return node;
        }
        for (TreeNode<T> child : node.getChildren()) {
            TreeNode<T> found = find(child, code);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    public boolean contains(String code) {
        return find(code).isPresent();
    }
}
