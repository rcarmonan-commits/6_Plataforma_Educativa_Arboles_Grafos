package co.edu.unicartagena.plataforma.service;

import co.edu.unicartagena.plataforma.model.Asignatura;
import co.edu.unicartagena.plataforma.model.ElementoAcademico;

import java.util.List;

/**
 * Consecuencias de eliminar un elemento de la estructura.
 *
 * @param elementos           todo lo que sale del arbol (el elemento y su contenido)
 * @param asignaturasRetiradas asignaturas que salen tambien del grafo
 * @param prerrequisitos      aristas del grafo que se eliminan con ellas
 */
public record ResultadoEliminacion(List<ElementoAcademico> elementos,
                                   List<Asignatura> asignaturasRetiradas,
                                   int prerrequisitos) {
}
