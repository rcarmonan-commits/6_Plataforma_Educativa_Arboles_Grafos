package co.edu.unicartagena.plataforma.tree;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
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

    /* ------------------------------------------------------------------ */
    /* Modificacion de la estructura                                        */
    /* ------------------------------------------------------------------ */

    /**
     * Elimina el nodo y todo su subarbol (politica de eliminacion en cascada).
     *
     * <p>Se desenlaza el nodo de la lista de hijos de su padre; con eso todos sus
     * descendientes dejan de ser alcanzables desde la raiz. Se devuelven los datos
     * eliminados, en preorden, para que quien llama pueda reaccionar (por ejemplo,
     * retirar del grafo las asignaturas que se fueron con el subarbol).</p>
     *
     * @return los datos eliminados: el nodo y todos sus descendientes
     */
    public List<T> remove(String code) {
        TreeNode<T> node = find(code)
                .orElseThrow(() -> new IllegalArgumentException("No existe el elemento " + code));
        List<T> removed = preorder(node);
        if (node.isRoot()) {
            root = null;
            size = 0;
        } else {
            node.getParent().removeChild(node);
            size -= removed.size();
        }
        return removed;
    }

    /**
     * Cambia de padre un nodo, llevandose todo su subarbol.
     *
     * <p>No se permite mover un nodo debajo de si mismo o de uno de sus
     * descendientes: eso crearia un ciclo y dejaria de ser un arbol.</p>
     */
    public void move(String code, String newParentCode) {
        TreeNode<T> node = find(code)
                .orElseThrow(() -> new IllegalArgumentException("No existe el elemento " + code));
        TreeNode<T> newParent = find(newParentCode)
                .orElseThrow(() -> new IllegalArgumentException("No existe el nuevo padre " + newParentCode));
        if (node.isRoot()) {
            throw new IllegalArgumentException("La raiz no se puede mover");
        }
        if (isAncestorOrSelf(node, newParent)) {
            throw new IllegalArgumentException("No se puede mover " + code + " dentro de su propio subarbol");
        }
        node.getParent().removeChild(node);
        newParent.addChild(node);
    }

    private boolean isAncestorOrSelf(TreeNode<T> candidate, TreeNode<T> node) {
        for (TreeNode<T> current = node; current != null; current = current.getParent()) {
            if (current == candidate) {
                return true;
            }
        }
        return false;
    }

    /* ------------------------------------------------------------------ */
    /* Consultas sobre las relaciones                                       */
    /* ------------------------------------------------------------------ */

    /** Hijos directos del nodo (no incluye nietos). */
    public List<T> children(String code) {
        TreeNode<T> node = require(code);
        List<T> result = new ArrayList<>();
        for (TreeNode<T> child : node.getChildren()) {
            result.add(child.getData());
        }
        return result;
    }

    /** Padre directo del nodo; vacio si el nodo es la raiz. */
    public Optional<T> parent(String code) {
        TreeNode<T> node = require(code);
        return node.isRoot() ? Optional.empty() : Optional.of(node.getParent().getData());
    }

    /** Camino desde la raiz hasta el nodo, ambos incluidos. */
    public List<T> pathFromRoot(String code) {
        LinkedList<T> path = new LinkedList<>();
        for (TreeNode<T> current = require(code); current != null; current = current.getParent()) {
            path.addFirst(current.getData());
        }
        return path;
    }

    /**
     * Nivel del nodo: numero de aristas desde la raiz. La raiz esta en el nivel 0.
     * Se calcula subiendo por las referencias al padre: O(nivel).
     */
    public int level(String code) {
        int level = 0;
        for (TreeNode<T> current = require(code); !current.isRoot(); current = current.getParent()) {
            level++;
        }
        return level;
    }

    /** Altura del arbol completo; -1 si esta vacio. */
    public int height() {
        return root == null ? -1 : height(root);
    }

    /** Altura del subarbol que empieza en el nodo indicado. */
    public int height(String code) {
        return height(require(code));
    }

    /**
     * Altura = aristas del camino mas largo desde el nodo hasta una hoja.
     * Una hoja tiene altura 0; cualquier otro nodo, 1 + la mayor altura de sus hijos.
     */
    private int height(TreeNode<T> node) {
        int max = -1;
        for (TreeNode<T> child : node.getChildren()) {
            max = Math.max(max, height(child));
        }
        return max + 1;
    }

    /** Datos de todos los nodos hoja (sin hijos). */
    public List<T> leaves() {
        List<T> result = new ArrayList<>();
        if (root != null) {
            collectLeaves(root, result);
        }
        return result;
    }

    private void collectLeaves(TreeNode<T> node, List<T> result) {
        if (node.isLeaf()) {
            result.add(node.getData());
        }
        for (TreeNode<T> child : node.getChildren()) {
            collectLeaves(child, result);
        }
    }

    private TreeNode<T> require(String code) {
        return find(code).orElseThrow(() -> new IllegalArgumentException("No existe el elemento " + code));
    }

    /** Datos del subarbol en preorden (el nodo y luego sus descendientes). */
    private List<T> preorder(TreeNode<T> start) {
        List<T> result = new ArrayList<>();
        Deque<TreeNode<T>> stack = new ArrayDeque<>();
        stack.push(start);
        while (!stack.isEmpty()) {
            TreeNode<T> node = stack.pop();
            result.add(node.getData());
            List<TreeNode<T>> children = node.getChildren();
            for (int i = children.size() - 1; i >= 0; i--) {
                stack.push(children.get(i));
            }
        }
        return result;
    }
}
