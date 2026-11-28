package co.edu.unicartagena.plataforma.graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Grafo dirigido y no ponderado, implementado con lista de adyacencia.
 *
 * <p>La estructura es un {@code Map<T, List<T>>}: la clave es el vertice y la
 * lista son los vertices a los que apunta (sus sucesores). Una arista
 * {@code A -> B} se guarda una sola vez, en la lista de A.</p>
 *
 * <p>Es dirigido porque un prerrequisito tiene sentido: "Programacion I es
 * prerrequisito de Programacion II" no significa lo contrario. No lleva pesos
 * porque un prerrequisito se cumple o no se cumple; no hay una distancia o un
 * costo que comparar entre una arista y otra.</p>
 *
 * <p>Se usa {@code LinkedHashMap} y {@code ArrayList} para que el orden de los
 * vecinos sea el de registro: asi BFS y DFS dan siempre el mismo resultado y se
 * pueden explicar paso a paso.</p>
 *
 * @param <T> tipo de vertice; necesita {@code equals}/{@code hashCode} coherentes
 */
public class Graph<T> {

    private final Map<T, List<T>> adjacency = new LinkedHashMap<>();
    private int edgeCount;

    /* ------------------------------------------------------------------ */
    /* Vertices                                                             */
    /* ------------------------------------------------------------------ */

    /** Registra un vertice sin conexiones. Devuelve false si ya existia. */
    public boolean addVertex(T vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("El vertice no puede ser nulo");
        }
        if (adjacency.containsKey(vertex)) {
            return false;
        }
        adjacency.put(vertex, new ArrayList<>());
        return true;
    }

    /**
     * Elimina el vertice y todas las aristas que dependen de el.
     *
     * <p>Las de salida se van con su lista. Las de entrada estan repartidas en las
     * listas de otros vertices, asi que hay que recorrer todas las listas y
     * quitarlo de cada una: O(V + E). Si no se hiciera, quedarian aristas
     * apuntando a un vertice que ya no existe.</p>
     *
     * @return cuantas aristas se eliminaron junto con el vertice
     */
    public int removeVertex(T vertex) {
        List<T> outgoing = adjacency.remove(vertex);
        if (outgoing == null) {
            throw new IllegalArgumentException("No existe el vertice " + vertex);
        }
        int removed = outgoing.size();
        for (List<T> neighbors : adjacency.values()) {
            if (neighbors.remove(vertex)) {
                removed++;
            }
        }
        edgeCount -= removed;
        return removed;
    }

    public boolean containsVertex(T vertex) {
        return adjacency.containsKey(vertex);
    }

    /** Vertices en orden de registro. */
    public Set<T> vertices() {
        return Collections.unmodifiableSet(adjacency.keySet());
    }

    public int vertexCount() {
        return adjacency.size();
    }

    public int edgeCount() {
        return edgeCount;
    }

    /* ------------------------------------------------------------------ */
    /* Aristas                                                              */
    /* ------------------------------------------------------------------ */

    /**
     * Crea la arista dirigida {@code from -> to}. Al ser dirigido, solo se agrega
     * a la lista de {@code from}; la lista de {@code to} no cambia.
     *
     * @return false si la arista ya existia
     */
    public boolean addEdge(T from, T to) {
        requireVertex(from);
        requireVertex(to);
        if (from.equals(to)) {
            throw new IllegalArgumentException("Un vertice no puede conectarse consigo mismo");
        }
        List<T> neighbors = adjacency.get(from);
        if (neighbors.contains(to)) {
            return false;
        }
        neighbors.add(to);
        edgeCount++;
        return true;
    }

    /** Elimina la arista {@code from -> to}. Devuelve false si no existia. */
    public boolean removeEdge(T from, T to) {
        requireVertex(from);
        requireVertex(to);
        boolean removed = adjacency.get(from).remove(to);
        if (removed) {
            edgeCount--;
        }
        return removed;
    }

    /** Conexion directa: basta mirar la lista de {@code from}. */
    public boolean hasEdge(T from, T to) {
        List<T> neighbors = adjacency.get(from);
        return neighbors != null && neighbors.contains(to);
    }

    /* ------------------------------------------------------------------ */
    /* Vecinos y grados                                                     */
    /* ------------------------------------------------------------------ */

    /** Sucesores: vertices a los que apunta (aristas de salida). */
    public List<T> successors(T vertex) {
        return Collections.unmodifiableList(requireVertex(vertex));
    }

    /**
     * Predecesores: vertices que apuntan a este (aristas de entrada). La lista de
     * adyacencia no los guarda, asi que se buscan en las listas de todos: O(V + E).
     */
    public List<T> predecessors(T vertex) {
        requireVertex(vertex);
        List<T> result = new ArrayList<>();
        for (Map.Entry<T, List<T>> entry : adjacency.entrySet()) {
            if (entry.getValue().contains(vertex)) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    /** Grado de salida: tamano de su lista de adyacencia. */
    public int outDegree(T vertex) {
        return requireVertex(vertex).size();
    }

    /** Grado de entrada: cuantas listas lo contienen. */
    public int inDegree(T vertex) {
        return predecessors(vertex).size();
    }

    private List<T> requireVertex(T vertex) {
        List<T> neighbors = adjacency.get(vertex);
        if (neighbors == null) {
            throw new IllegalArgumentException("No existe el vertice " + vertex);
        }
        return neighbors;
    }
}
