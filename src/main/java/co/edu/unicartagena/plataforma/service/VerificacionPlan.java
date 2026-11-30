package co.edu.unicartagena.plataforma.service;

import co.edu.unicartagena.plataforma.model.Asignatura;

import java.util.List;

/**
 * Resultado de revisar todo el plan de estudios.
 *
 * @param ciclo         un ciclo de prerrequisitos, o vacio si no hay
 * @param ordenSugerido orden topologico: un orden en que se pueden cursar todas
 *                      las asignaturas respetando los prerrequisitos (vacio si hay ciclo)
 */
public record VerificacionPlan(List<Asignatura> ciclo, List<Asignatura> ordenSugerido) {

    public boolean esValido() {
        return ciclo.isEmpty();
    }
}
