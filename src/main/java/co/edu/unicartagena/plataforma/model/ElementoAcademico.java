package co.edu.unicartagena.plataforma.model;

import co.edu.unicartagena.plataforma.tree.Identificable;

import java.util.Objects;

/**
 * Base comun de todo lo que forma la estructura academica.
 *
 * <p>El codigo es la identidad del elemento y no cambia nunca: es lo que el arbol
 * usa para buscar y lo que el grafo usa para reconocer una asignatura. El nombre,
 * en cambio, se puede modificar sin tocar ninguna relacion.</p>
 */
public abstract class ElementoAcademico implements Identificable {

    private final String codigo;
    private String nombre;

    protected ElementoAcademico(String codigo, String nombre) {
        this.codigo = normalizarCodigo(codigo);
        setNombre(nombre);
    }

    /** Nivel de la jerarquia al que pertenece este elemento. */
    public abstract NivelAcademico getNivel();

    /** Datos propios del tipo de elemento, para mostrarlos en las consultas. */
    public abstract String detalle();

    @Override
    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio");
        }
        this.nombre = nombre.trim();
    }

    /** Los codigos se comparan sin importar mayusculas ni espacios sobrantes. */
    public static String normalizarCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El codigo no puede estar vacio");
        }
        return codigo.trim().toUpperCase();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ElementoAcademico otro)) {
            return false;
        }
        return codigo.equals(otro.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
