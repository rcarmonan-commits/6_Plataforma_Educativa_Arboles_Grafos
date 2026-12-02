package co.edu.unicartagena.plataforma.service;

import co.edu.unicartagena.plataforma.data.DatosIniciales;
import co.edu.unicartagena.plataforma.model.ElementoAcademico;
import co.edu.unicartagena.plataforma.tree.TreeVisit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Los dibujos deben corresponder a los datos: mismos nodos, mismas aristas, mismo orden. */
class DibujoSvgTest {

    private PlataformaEducativa plataforma;

    @BeforeEach
    void cargar() {
        plataforma = DatosIniciales.crearPlataforma();
    }

    @Test
    void elArbolDibujaCadaNodoYUnaConexionPorRelacionPadreHijo() {
        String svg = DibujoSvg.arbol(plataforma);
        List<String> codigos = textosEnNegrita(svg);
        List<String> preorden = plataforma.recorridoPreorden().stream()
                .map(TreeVisit::data).map(ElementoAcademico::getCodigo).toList();
        assertEquals(preorden, codigos, "las cajas aparecen en el mismo orden del preorden");
        // Los conectores padre -> hijo llevan su propio color; asi no se cuenta la definicion de la punta de flecha.
        assertEquals(plataforma.totalElementos() - 1, contar(svg, "stroke=\"#5b6b7b\""),
                "una conexion por cada nodo excepto la raiz");
    }

    @Test
    void elGrafoDibujaCadaAsignaturaYCadaPrerrequisito() {
        String svg = DibujoSvg.grafo(plataforma);
        List<String> codigos = textosEnNegrita(svg);
        assertEquals(plataforma.totalAsignaturas(), codigos.size());
        assertTrue(codigos.containsAll(plataforma.asignaturas().stream().map(ElementoAcademico::getCodigo).toList()));
        assertEquals(plataforma.totalPrerrequisitos(), contar(svg, "marker-end=\"url(#flecha)\""),
                "una flecha por cada arista");
        assertTrue(svg.contains("stroke-dasharray=\"5 4\""), "la asignatura aislada va punteada");
    }

    @Test
    void losDibujosCambianCuandoCambiaLaEstructura() {
        int antes = contar(DibujoSvg.grafo(plataforma), "marker-end=\"url(#flecha)\"");
        plataforma.eliminarPrerrequisito("POO", "EDD");
        assertEquals(antes - 1, contar(DibujoSvg.grafo(plataforma), "marker-end=\"url(#flecha)\""));
    }

    private static List<String> textosEnNegrita(String svg) {
        List<String> textos = new ArrayList<>();
        Matcher m = Pattern.compile("font-weight=\"bold\" fill=\"[^\"]+\" text-anchor=\"middle\">([^<]+)</text>").matcher(svg);
        while (m.find()) {
            textos.add(m.group(1));
        }
        return textos;
    }

    private static int contar(String texto, String patron) {
        int n = 0;
        for (int i = texto.indexOf(patron); i >= 0; i = texto.indexOf(patron, i + 1)) {
            n++;
        }
        return n;
    }
}
