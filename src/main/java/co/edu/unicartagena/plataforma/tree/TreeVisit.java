package co.edu.unicartagena.plataforma.tree;

/**
 * Un paso de un recorrido: que nodo se visito y en que nivel esta.
 *
 * <p>Guardar el nivel junto al dato permite mostrar por que el recorrido produce
 * ese orden, y no solo la lista de nombres.</p>
 *
 * @param data  dato del nodo visitado
 * @param level nivel del nodo (la raiz es 0)
 */
public record TreeVisit<T>(T data, int level) {
}
