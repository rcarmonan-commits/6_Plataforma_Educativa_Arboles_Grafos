package co.edu.unicartagena.plataforma.model;

/** Programa academico (carrera) que pertenece a una facultad y se divide en semestres. */
public class Programa extends ElementoAcademico {

    private String modalidad;

    public Programa(String codigo, String nombre, String modalidad) {
        super(codigo, nombre);
        this.modalidad = modalidad;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        this.modalidad = modalidad;
    }

    @Override
    public NivelAcademico getNivel() {
        return NivelAcademico.PROGRAMA;
    }

    @Override
    public String detalle() {
        return "Modalidad: " + modalidad;
    }
}
