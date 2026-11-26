package co.edu.unicartagena.plataforma.tree;

/**
 * Contrato minimo que el arbol exige a lo que guarda: un codigo unico.
 *
 * <p>El arbol es generico y no sabe nada de facultades ni asignaturas; solo
 * necesita una forma de reconocer cada elemento para buscarlo, moverlo o
 * eliminarlo. Ese identificador es el codigo.</p>
 */
public interface Identificable {

    /** Codigo unico del elemento dentro de toda la estructura. */
    String getCodigo();
}
