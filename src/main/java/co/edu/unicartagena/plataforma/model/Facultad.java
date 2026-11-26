package co.edu.unicartagena.plataforma.model;

/** Raiz de la estructura academica: la facultad que ofrece los programas. */
public class Facultad extends ElementoAcademico {

    private String sede;

    public Facultad(String codigo, String nombre, String sede) {
        super(codigo, nombre);
        this.sede = sede;
    }

    public String getSede() {
        return sede;
    }

    public void setSede(String sede) {
        this.sede = sede;
    }

    @Override
    public NivelAcademico getNivel() {
        return NivelAcademico.FACULTAD;
    }

    @Override
    public String detalle() {
        return "Sede: " + sede;
    }
}
