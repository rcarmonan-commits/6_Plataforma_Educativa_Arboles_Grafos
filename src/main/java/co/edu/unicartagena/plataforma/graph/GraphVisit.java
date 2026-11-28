package co.edu.unicartagena.plataforma.graph;

/**
 * Un paso de BFS o DFS: el vertice visitado, a que profundidad se descubrio y
 * desde que vertice se llego a el.
 *
 * <p>En BFS la profundidad es la distancia minima (en aristas) desde el origen.
 * En DFS es la profundidad de la rama por la que se bajo, que puede ser mayor.
 * Comparar ambas columnas explica por que los dos recorridos difieren.</p>
 *
 * @param vertex  vertice visitado
 * @param depth   distancia (BFS) o profundidad de la rama (DFS) desde el origen
 * @param from    vertice desde el que se descubrio; {@code null} para el origen
 */
public record GraphVisit<T>(T vertex, int depth, T from) {
}
