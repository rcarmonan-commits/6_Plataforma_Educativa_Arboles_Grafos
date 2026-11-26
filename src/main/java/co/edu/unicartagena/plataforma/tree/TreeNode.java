package co.edu.unicartagena.plataforma.tree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Nodo de un arbol general (n-ario).
 *
 * <p>Cada nodo guarda su dato, la lista de sus hijos directos y una referencia a
 * su padre. La lista permite que un nodo tenga cualquier cantidad de hijos (un
 * semestre puede tener cinco o seis asignaturas); la referencia al padre permite
 * responder "a que pertenece" y calcular el nivel subiendo hasta la raiz, sin
 * recorrer el arbol entero.</p>
 *
 * @param <T> tipo del dato guardado en el nodo
 */
public class TreeNode<T> {

    private final T data;
    private TreeNode<T> parent;
    private final List<TreeNode<T>> children = new ArrayList<>();

    public TreeNode(T data) {
        if (data == null) {
            throw new IllegalArgumentException("El nodo necesita un dato");
        }
        this.data = data;
    }

    public T getData() {
        return data;
    }

    public TreeNode<T> getParent() {
        return parent;
    }

    /** Hijos directos, en el orden en que se agregaron. Solo lectura. */
    public List<TreeNode<T>> getChildren() {
        return Collections.unmodifiableList(children);
    }

    /** Enlaza {@code child} como ultimo hijo de este nodo y fija su padre. */
    void addChild(TreeNode<T> child) {
        child.parent = this;
        children.add(child);
    }

    /** Desenlaza {@code child}; el hijo conserva su propio subarbol. */
    boolean removeChild(TreeNode<T> child) {
        boolean removed = children.remove(child);
        if (removed) {
            child.parent = null;
        }
        return removed;
    }

    public boolean isRoot() {
        return parent == null;
    }

    /** Una hoja es un nodo sin hijos. */
    public boolean isLeaf() {
        return children.isEmpty();
    }

    @Override
    public String toString() {
        return String.valueOf(data);
    }
}
