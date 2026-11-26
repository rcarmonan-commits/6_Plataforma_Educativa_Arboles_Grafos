package co.edu.unicartagena.plataforma.model;

/** Unidad tematica de una asignatura; es el ultimo nivel de la jerarquia (siempre hoja). */
public class UnidadAcademica extends ElementoAcademico {

    private String temas;

    public UnidadAcademica(String codigo, String nombre, String temas) {
        super(codigo, nombre);
        this.temas = temas;
    }

    public String getTemas() {
        return temas;
    }

    public void setTemas(String temas) {
        this.temas = temas;
    }

    @Override
    public NivelAcademico getNivel() {
        return NivelAcademico.UNIDAD;
    }

    @Override
    public String detalle() {
        return "Temas: " + temas;
    }
}
