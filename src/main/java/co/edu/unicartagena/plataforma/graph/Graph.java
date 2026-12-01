package co.edu.unicartagena.plataforma.graph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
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

    /**
     * Vista de solo lectura de la lista de adyacencia, para mostrarla tal como
     * esta guardada: cada vertice con la lista de vertices a los que apunta.
     */
    public Map<T, List<T>> adjacencyView() {
        Map<T, List<T>> view = new LinkedHashMap<>();
        adjacency.forEach((vertex, neighbors) -> view.put(vertex, Collections.unmodifiableList(neighbors)));
        return Collections.unmodifiableMap(view);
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

    /* ------------------------------------------------------------------ */
    /* Recorridos                                                           */
    /* ------------------------------------------------------------------ */

    /**
     * Breadth-First Search (recorrido en anchura) con una cola.
     *
     * <ol>
     *   <li>Se marca el origen como visitado y se encola.</li>
     *   <li>Se saca el primero de la cola y se revisa su lista de adyacencia.</li>
     *   <li>Cada vecino no visitado se marca, se registra a distancia + 1 y se
     *       encola al final.</li>
     * </ol>
     *
     * <p>Como la cola es FIFO, todos los vertices a distancia k se procesan antes
     * que cualquiera a distancia k+1: el recorrido avanza por niveles. Se marca al
     * encolar (no al sacar) para no encolar dos veces el mismo vertice.</p>
     */
    public List<GraphVisit<T>> bfs(T start) {
        requireVertex(start);
        List<GraphVisit<T>> visits = new ArrayList<>();
        Map<T, Integer> distance = new HashMap<>();
        Queue<T> queue = new ArrayDeque<>();

        distance.put(start, 0);
        visits.add(new GraphVisit<>(start, 0, null));
        queue.offer(start);
        while (!queue.isEmpty()) {
            T current = queue.poll();
            for (T neighbor : adjacency.get(current)) {
                if (!distance.containsKey(neighbor)) {
                    int d = distance.get(current) + 1;
                    distance.put(neighbor, d);
                    visits.add(new GraphVisit<>(neighbor, d, current));
                    queue.offer(neighbor);
                }
            }
        }
        return visits;
    }

    /** BFS agrupado por niveles de distancia: nivel 0 el origen, nivel 1 sus vecinos... */
    public List<List<T>> bfsLevels(T start) {
        List<List<T>> levels = new ArrayList<>();
        for (GraphVisit<T> visit : bfs(start)) {
            if (visit.depth() == levels.size()) {
                levels.add(new ArrayList<>());
            }
            levels.get(visit.depth()).add(visit.vertex());
        }
        return levels;
    }

    /**
     * Depth-First Search (recorrido en profundidad), recursivo.
     *
     * <p>Desde el vertice actual se toma el primer vecino no visitado y se baja
     * por el inmediatamente, sin mirar los demas; solo cuando esa rama se agota
     * (no quedan vecinos sin visitar) la recursion regresa y prueba el siguiente
     * vecino. La pila es la propia pila de llamadas de Java.</p>
     */
    public List<GraphVisit<T>> dfs(T start) {
        requireVertex(start);
        List<GraphVisit<T>> visits = new ArrayList<>();
        dfs(start, null, 0, new HashSet<>(), visits);
        return visits;
    }

    private void dfs(T current, T from, int depth, Set<T> visited, List<GraphVisit<T>> visits) {
        visited.add(current);
        visits.add(new GraphVisit<>(current, depth, from));
        for (T neighbor : adjacency.get(current)) {
            if (!visited.contains(neighbor)) {
                dfs(neighbor, current, depth + 1, visited, visits);
            }
        }
    }

    /* ------------------------------------------------------------------ */
    /* Caminos                                                              */
    /* ------------------------------------------------------------------ */

    /**
     * Camino con la menor cantidad de aristas de {@code from} a {@code to}.
     *
     * <p>Es un BFS que, ademas, recuerda en {@code parent} desde que vertice se
     * descubrio cada uno. Como BFS llega primero por el camino mas corto, al
     * alcanzar el destino basta seguir {@code parent} hacia atras hasta el origen
     * y voltear la lista. Si la cola se vacia sin llegar, no hay camino.</p>
     *
     * @return el camino, origen y destino incluidos; vacio si no existe
     */
    public List<T> shortestPath(T from, T to) {
        requireVertex(from);
        requireVertex(to);
        Map<T, T> parent = new HashMap<>();
        Set<T> visited = new HashSet<>();
        Queue<T> queue = new ArrayDeque<>();
        visited.add(from);
        queue.offer(from);
        while (!queue.isEmpty()) {
            T current = queue.poll();
            if (current.equals(to)) {
                return rebuildPath(parent, from, to);
            }
            for (T neighbor : adjacency.get(current)) {
                if (visited.add(neighbor)) {
                    parent.put(neighbor, current);
                    queue.offer(neighbor);
                }
            }
        }
        return List.of();
    }

    /** Existe camino si el BFS desde {@code from} alcanza a {@code to}. */
    public boolean hasPath(T from, T to) {
        return !shortestPath(from, to).isEmpty();
    }

    private List<T> rebuildPath(Map<T, T> parent, T from, T to) {
        LinkedList<T> path = new LinkedList<>();
        for (T step = to; step != null; step = parent.get(step)) {
            path.addFirst(step);
            if (step.equals(from)) {
                break;
            }
        }
        return path;
    }

    /**
     * Todos los vertices desde los que se puede llegar a {@code vertex}
     * (sus antecesores directos e indirectos), por niveles de distancia.
     *
     * <p>Es un BFS sobre las aristas al reves: desde el vertice se va a sus
     * predecesores, luego a los predecesores de esos, etc.</p>
     */
    public List<List<T>> ancestorsByLevel(T vertex) {
        requireVertex(vertex);
        List<List<T>> levels = new ArrayList<>();
        Set<T> visited = new HashSet<>();
        visited.add(vertex);
        List<T> frontier = List.of(vertex);
        while (true) {
            List<T> next = new ArrayList<>();
            for (T current : frontier) {
                for (T predecessor : predecessors(current)) {
                    if (visited.add(predecessor)) {
                        next.add(predecessor);
                    }
                }
            }
            if (next.isEmpty()) {
                return levels;
            }
            levels.add(next);
            frontier = next;
        }
    }

    /* ------------------------------------------------------------------ */
    /* Ciclos y orden topologico                                            */
    /* ------------------------------------------------------------------ */

    private enum Color { BLANCO, GRIS, NEGRO }

    /**
     * Busca un ciclo dirigido con DFS de tres colores.
     *
     * <p>BLANCO = no visitado, GRIS = en la rama actual (todavia en la pila de
     * llamadas), NEGRO = terminado. Si desde un vertice GRIS se encuentra una
     * arista hacia otro vertice GRIS, esa arista regresa a la rama que se esta
     * explorando: hay un ciclo. Se reconstruye siguiendo {@code parent}.</p>
     *
     * @return los vertices del ciclo, repitiendo el primero al final; vacio si no hay
     */
    public List<T> findCycle() {
        Map<T, Color> color = new HashMap<>();
        Map<T, T> parent = new HashMap<>();
        for (T vertex : adjacency.keySet()) {
            color.put(vertex, Color.BLANCO);
        }
        for (T vertex : adjacency.keySet()) {
            if (color.get(vertex) == Color.BLANCO) {
                List<T> cycle = findCycle(vertex, color, parent);
                if (!cycle.isEmpty()) {
                    return cycle;
                }
            }
        }
        return List.of();
    }

    private List<T> findCycle(T current, Map<T, Color> color, Map<T, T> parent) {
        color.put(current, Color.GRIS);
        for (T neighbor : adjacency.get(current)) {
            if (color.get(neighbor) == Color.GRIS) {
                LinkedList<T> cycle = new LinkedList<>();
                cycle.add(neighbor);
                for (T step = current; !step.equals(neighbor); step = parent.get(step)) {
                    cycle.addFirst(step);
                }
                cycle.addFirst(neighbor);
                return cycle;
            }
            if (color.get(neighbor) == Color.BLANCO) {
                parent.put(neighbor, current);
                List<T> cycle = findCycle(neighbor, color, parent);
                if (!cycle.isEmpty()) {
                    return cycle;
                }
            }
        }
        color.put(current, Color.NEGRO);
        return List.of();
    }

    public boolean hasCycle() {
        return !findCycle().isEmpty();
    }

    /**
     * Ciclo que se formaria al agregar {@code from -> to}, sin agregarla.
     *
     * <p>La arista nueva cierra un ciclo si y solo si ya existe un camino de
     * {@code to} a {@code from}. Ese camino, mas la arista nueva, es el ciclo.</p>
     */
    public List<T> cycleIfAdded(T from, T to) {
        List<T> back = shortestPath(to, from);
        if (back.isEmpty()) {
            return List.of();
        }
        List<T> cycle = new ArrayList<>(back);
        cycle.add(to);
        return cycle;
    }

    /**
     * Orden topologico (algoritmo de Kahn): un orden de los vertices en el que
     * cada arista {@code A -> B} deja a A antes que B.
     *
     * <p>Se encolan los vertices con grado de entrada 0; al sacar uno se "borran"
     * sus aristas de salida restando 1 al grado de entrada de sus vecinos, y los
     * que llegan a 0 se encolan. Si al final no salieron todos, los que quedaron
     * forman o dependen de un ciclo y no existe orden.</p>
     *
     * @return el orden, o vacio si el grafo tiene ciclos
     */
    public List<T> topologicalOrder() {
        Map<T, Integer> inDegree = new LinkedHashMap<>();
        for (T vertex : adjacency.keySet()) {
            inDegree.put(vertex, 0);
        }
        for (List<T> neighbors : adjacency.values()) {
            for (T neighbor : neighbors) {
                inDegree.merge(neighbor, 1, Integer::sum);
            }
        }
        Queue<T> queue = new ArrayDeque<>();
        inDegree.forEach((vertex, degree) -> {
            if (degree == 0) {
                queue.offer(vertex);
            }
        });
        List<T> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            T current = queue.poll();
            order.add(current);
            for (T neighbor : adjacency.get(current)) {
                if (inDegree.merge(neighbor, -1, Integer::sum) == 0) {
                    queue.offer(neighbor);
                }
            }
        }
        return order.size() == adjacency.size() ? order : List.of();
    }

    /* ------------------------------------------------------------------ */
    /* Componentes                                                          */
    /* ------------------------------------------------------------------ */

    /**
     * Componentes conexos ignorando la direccion de las aristas (debilmente
     * conexos). Muestra grupos de vertices sin ninguna relacion entre si, por
     * ejemplo las asignaturas de dos programas distintos o una electiva aislada.
     */
    public List<List<T>> weaklyConnectedComponents() {
        Map<T, List<T>> undirected = new LinkedHashMap<>();
        for (T vertex : adjacency.keySet()) {
            undirected.put(vertex, new ArrayList<>());
        }
        adjacency.forEach((vertex, neighbors) -> {
            for (T neighbor : neighbors) {
                undirected.get(vertex).add(neighbor);
                undirected.get(neighbor).add(vertex);
            }
        });
        List<List<T>> components = new ArrayList<>();
        Set<T> visited = new HashSet<>();
        for (T vertex : undirected.keySet()) {
            if (visited.add(vertex)) {
                List<T> component = new ArrayList<>();
                Queue<T> queue = new ArrayDeque<>();
                queue.offer(vertex);
                while (!queue.isEmpty()) {
                    T current = queue.poll();
                    component.add(current);
                    for (T neighbor : undirected.get(current)) {
                        if (visited.add(neighbor)) {
                            queue.offer(neighbor);
                        }
                    }
                }
                components.add(component);
            }
        }
        return components;
    }

    private List<T> requireVertex(T vertex) {
        List<T> neighbors = adjacency.get(vertex);
        if (neighbors == null) {
            throw new IllegalArgumentException("No existe el vertice " + vertex);
        }
        return neighbors;
    }
}
