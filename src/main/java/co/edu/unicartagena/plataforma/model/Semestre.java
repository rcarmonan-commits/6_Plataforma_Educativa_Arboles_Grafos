package co.edu.unicartagena.plataforma.model;

/** Semestre de un programa; agrupa las asignaturas que se cursan en ese periodo. */
public class Semestre extends ElementoAcademico {

    private final int numero;

    public Semestre(String codigo, String nombre, int numero) {
        super(codigo, nombre);
        if (numero < 1) {
            throw new IllegalArgumentException("El número de semestre debe ser 1 o mayor");
        }
        this.numero = numero;
    }

    public int getNumero() {
        return numero;
    }

    @Override
    public NivelAcademico getNivel() {
        return NivelAcademico.SEMESTRE;
    }

    @Override
    public String detalle() {
        return "Semestre numero " + numero;
    }
}
