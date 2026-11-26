package co.edu.unicartagena.plataforma.model;

/**
 * Niveles de la jerarquia academica, en el orden en que se anidan.
 *
 * <p>Cada nivel solo admite hijos del nivel siguiente: una facultad contiene
 * programas, un programa contiene semestres, un semestre contiene asignaturas y
 * una asignatura contiene unidades. La unidad es el ultimo nivel (siempre hoja).</p>
 */
public enum NivelAcademico {

    FACULTAD("Facultad"),
    PROGRAMA("Programa"),
    SEMESTRE("Semestre"),
    ASIGNATURA("Asignatura"),
    UNIDAD("Unidad");

    private final String etiqueta;

    NivelAcademico(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** Nivel que puede colgar directamente de este, o {@code null} si es el ultimo. */
    public NivelAcademico nivelHijo() {
        NivelAcademico[] niveles = values();
        int siguiente = ordinal() + 1;
        return siguiente < niveles.length ? niveles[siguiente] : null;
    }

    /** Indica si un elemento de {@code nivel} puede ser hijo directo de este. */
    public boolean admiteHijo(NivelAcademico nivel) {
        return nivelHijo() == nivel;
    }
}
