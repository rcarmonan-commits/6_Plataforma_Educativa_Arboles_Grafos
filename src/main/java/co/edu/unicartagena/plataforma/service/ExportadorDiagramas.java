package co.edu.unicartagena.plataforma.service;

import co.edu.unicartagena.plataforma.model.Asignatura;
import co.edu.unicartagena.plataforma.model.ElementoAcademico;
import co.edu.unicartagena.plataforma.model.NivelAcademico;
import co.edu.unicartagena.plataforma.model.Semestre;
import co.edu.unicartagena.plataforma.tree.TreeVisit;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Genera los diagramas del arbol y del grafo en formato Mermaid a partir de los
 * datos que tiene la aplicacion en ese momento.
 *
 * <p>Asi los diagramas del informe y del README salen de la misma estructura que
 * se ve al ejecutar, y no de un dibujo hecho aparte que pueda desalinearse.</p>
 */
public final class ExportadorDiagramas {

    private ExportadorDiagramas() {
    }

    /** Arbol de arriba hacia abajo: cada flecha es una relacion padre -> hijo. */
    public static String arbolMermaid(PlataformaEducativa p) {
        StringBuilder out = new StringBuilder("flowchart TD\n");
        for (TreeVisit<ElementoAcademico> visita : p.recorridoPreorden()) {
            ElementoAcademico e = visita.data();
            out.append("    ").append(id(e)).append("[\"").append(e.getCodigo()).append("<br/>")
               .append(e.getNombre()).append("\"]:::").append(e.getNivel().name().toLowerCase()).append('\n');
            p.padre(e.getCodigo()).ifPresent(padre ->
                    out.append("    ").append(id(padre)).append(" --> ").append(id(e)).append('\n'));
        }
        out.append(estilos());
        return out.toString();
    }

    /**
     * Grafo de izquierda a derecha: cada flecha es "prerrequisito de". Las
     * asignaturas se agrupan por el semestre al que pertenecen en el arbol.
     */
    public static String grafoMermaid(PlataformaEducativa p) {
        StringBuilder out = new StringBuilder("flowchart LR\n");
        Map<String, List<Asignatura>> porSemestre = new LinkedHashMap<>();
        for (Asignatura a : p.asignaturas()) {
            String grupo = p.programaDe(a).map(ElementoAcademico::getCodigo).orElse("?") + " · "
                    + p.semestreDe(a).map(Semestre::getNombre).orElse("?");
            porSemestre.computeIfAbsent(grupo, k -> new ArrayList<>()).add(a);
        }
        int n = 0;
        for (Map.Entry<String, List<Asignatura>> grupo : porSemestre.entrySet()) {
            out.append("    subgraph G").append(n++).append("[\"").append(grupo.getKey()).append("\"]\n");
            for (Asignatura a : grupo.getValue()) {
                out.append("        ").append(id(a)).append("[\"").append(a.getCodigo()).append("<br/>")
                   .append(a.getNombre()).append("\"]\n");
            }
            out.append("    end\n");
        }
        p.listaAdyacencia().forEach((origen, destinos) -> {
            for (Asignatura destino : destinos) {
                out.append("    ").append(id(origen)).append(" --> ").append(id(destino)).append('\n');
            }
        });
        return out.toString();
    }

    private static String estilos() {
        StringBuilder out = new StringBuilder();
        String[] colores = {"#1f4e79", "#2e75b6", "#9dc3e6", "#deebf7", "#f2f2f2"};
        String[] texto = {"#ffffff", "#ffffff", "#000000", "#000000", "#000000"};
        for (NivelAcademico nivel : NivelAcademico.values()) {
            out.append("    classDef ").append(nivel.name().toLowerCase())
               .append(" fill:").append(colores[nivel.ordinal()])
               .append(",color:").append(texto[nivel.ordinal()])
               .append(",stroke:#1f4e79\n");
        }
        return out.toString();
    }

    private static String id(ElementoAcademico e) {
        return e.getCodigo().replaceAll("[^A-Za-z0-9]", "_");
    }
}
