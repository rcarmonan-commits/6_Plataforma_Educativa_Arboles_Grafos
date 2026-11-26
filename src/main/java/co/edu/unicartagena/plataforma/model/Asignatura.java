package co.edu.unicartagena.plataforma.model;

/**
 * Asignatura de un semestre.
 *
 * <p>Es el punto de union de las dos estructuras: en el arbol es hija de un
 * semestre y madre de sus unidades; en el grafo es un vertice cuyas aristas son
 * los prerrequisitos. Es el mismo objeto en ambos lados.</p>
 */
public class Asignatura extends ElementoAcademico {

    private int creditos;

    public Asignatura(String codigo, String nombre, int creditos) {
        super(codigo, nombre);
        setCreditos(creditos);
    }

    public int getCreditos() {
        return creditos;
    }

    public void setCreditos(int creditos) {
        if (creditos < 1) {
            throw new IllegalArgumentException("Los creditos deben ser 1 o mas");
        }
        this.creditos = creditos;
    }

    @Override
    public NivelAcademico getNivel() {
        return NivelAcademico.ASIGNATURA;
    }

    @Override
    public String detalle() {
        return creditos + " creditos";
    }
}
