package co.edu.unicartagena.plataforma.service;

import co.edu.unicartagena.plataforma.model.Asignatura;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Se lanza cuando un prerrequisito nuevo cerraria un ciclo: ninguna asignatura
 * del ciclo podria cursarse nunca, porque cada una espera a la anterior.
 */
public class PrerrequisitoCircularException extends RuntimeException {

    private final transient List<Asignatura> ciclo;

    public PrerrequisitoCircularException(List<Asignatura> ciclo) {
        super("El prerrequisito crearia un ciclo: " + ciclo.stream()
                .map(Asignatura::getCodigo)
                .collect(Collectors.joining(" -> ")));
        this.ciclo = List.copyOf(ciclo);
    }

    public List<Asignatura> getCiclo() {
        return ciclo;
    }
}
