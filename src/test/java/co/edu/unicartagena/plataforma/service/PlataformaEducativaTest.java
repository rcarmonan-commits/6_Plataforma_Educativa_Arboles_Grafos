package co.edu.unicartagena.plataforma.service;

import co.edu.unicartagena.plataforma.data.DatosIniciales;
import co.edu.unicartagena.plataforma.graph.GraphVisit;
import co.edu.unicartagena.plataforma.model.Asignatura;
import co.edu.unicartagena.plataforma.model.ElementoAcademico;
import co.edu.unicartagena.plataforma.model.Semestre;
import co.edu.unicartagena.plataforma.model.UnidadAcademica;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlataformaEducativaTest {

    private PlataformaEducativa plataforma;

    @BeforeEach
    void cargar() {
        plataforma = DatosIniciales.crearPlataforma();
    }

    @Test
    void losDatosCumplenLosMinimosDeLaGuia() {
        assertTrue(plataforma.totalElementos() >= 15, "arbol con 15 nodos o mas");
        assertEquals(40, plataforma.totalElementos());
        assertEquals(4, plataforma.altura());
        assertTrue(plataforma.hijos("FING").size() < plataforma.totalElementos() - 1,
                "no todos los nodos cuelgan de la raiz");
        assertTrue(plataforma.totalAsignaturas() >= 12, "grafo con 12 vertices o mas");
        assertTrue(plataforma.totalPrerrequisitos() >= 18, "grafo con 18 aristas o mas");
        assertEquals(23, plataforma.totalAsignaturas());
        assertEquals(22, plataforma.totalPrerrequisitos());
    }

    @Test
    void laAsignaturaDelArbolEsElMismoObjetoQueElVertice() {
        Asignatura enArbol = (Asignatura) plataforma.buscarObligatorio("EDD");
        Asignatura enGrafo = plataforma.asignaturasQueHabilita("POO").get(0);
        assertSame(enArbol, enGrafo);
    }

    @Test
    void registrarAsignaturaLaAgregaAlArbolYAlGrafo() {
        plataforma.registrarElemento("ISW-S4", new Asignatura("RED", "Redes de Computadores", 3));
        assertEquals("ISW-S4", plataforma.padre("RED").orElseThrow().getCodigo());
        assertEquals(24, plataforma.totalAsignaturas());
        assertEquals(3, plataforma.nivel("RED"));
    }

    @Test
    void laJerarquiaSeRespeta() {
        assertThrows(IllegalArgumentException.class,
                () -> plataforma.registrarElemento("ISW", new Asignatura("X1", "Sin semestre", 3)));
        assertThrows(IllegalArgumentException.class,
                () -> plataforma.registrarElemento("POO-U1", new UnidadAcademica("X2", "Bajo unidad", "-")));
        assertThrows(IllegalArgumentException.class,
                () -> plataforma.registrarElemento("ISW-S1", new Semestre("X3", "Semestre dentro de semestre", 9)));
    }

    @Test
    void buscarExistenteEInexistente() {
        assertTrue(plataforma.buscar("EDD-U4").isPresent());
        assertTrue(plataforma.buscar("CAL-9").isEmpty());
    }

    @Test
    void modificarConservaRelaciones() {
        plataforma.modificarElemento("EDD", "Estructuras de Datos y Algoritmos", "4");
        Asignatura edd = plataforma.asignatura("EDD");
        assertEquals(4, edd.getCreditos());
        assertEquals(4, plataforma.hijos("EDD").size());
        assertEquals(List.of("MDI", "POO"), codigos(plataforma.prerrequisitosDirectos("EDD")));
    }

    @Test
    void eliminarEnCascadaRetiraAsignaturasDelGrafo() {
        ResultadoEliminacion previa = plataforma.previsualizarEliminacion("ISW-S3");
        ResultadoEliminacion r = plataforma.eliminarElemento("ISW-S3");
        assertEquals(previa.prerrequisitos(), r.prerrequisitos());
        // semestre + 4 asignaturas + 4 unidades de EDD
        assertEquals(9, r.elementos().size());
        assertEquals(List.of("EDD", "BD1", "CVE", "PYE"), codigos(r.asignaturasRetiradas()));
        // aristas que tocaban EDD, BD1, CVE o PYE
        assertEquals(11, r.prerrequisitos());
        assertEquals(19, plataforma.totalAsignaturas());
        assertEquals(11, plataforma.totalPrerrequisitos());
        assertEquals(31, plataforma.totalElementos());
        assertTrue(plataforma.asignaturasQueHabilita("POO").stream().noneMatch(a -> a.getCodigo().equals("EDD")));
    }

    @Test
    void laFacultadNoSePuedeEliminar() {
        assertThrows(IllegalArgumentException.class, () -> plataforma.eliminarElemento("FING"));
    }

    @Test
    void moverAsignaturaConservaUnidadesYPrerrequisitos() {
        plataforma.moverElemento("SOP", "ISW-S3");
        assertEquals("ISW-S3", plataforma.padre("SOP").orElseThrow().getCodigo());
        assertTrue(plataforma.esPrerrequisitoDirecto("EDD", "SOP"));
        assertThrows(IllegalArgumentException.class, () -> plataforma.moverElemento("SOP", "ISW"));
    }

    @Test
    void gradosDeEntradaYSalida() {
        assertEquals(3, plataforma.gradoSalida("POO"));
        assertEquals(1, plataforma.gradoEntrada("POO"));
        assertEquals(3, plataforma.gradoEntrada("IS1"));
        assertEquals(0, plataforma.gradoEntrada("ETI") + plataforma.gradoSalida("ETI"));
    }

    @Test
    void conexionDirectaExistenteEInexistente() {
        assertTrue(plataforma.esPrerrequisitoDirecto("POO", "EDD"));
        assertFalse(plataforma.esPrerrequisitoDirecto("IPR", "EDD"));
        assertFalse(plataforma.esPrerrequisitoDirecto("EDD", "POO"));
    }

    @Test
    void bfsYDfsDesdePooDanOrdenesDistintos() {
        List<String> bfs = plataforma.recorridoBfs("POO").stream().map(v -> v.vertex().getCodigo()).toList();
        List<String> dfs = plataforma.recorridoDfs("POO").stream().map(v -> v.vertex().getCodigo()).toList();
        assertEquals(List.of("POO", "EDD", "BD1", "IS1", "AAL", "SOP", "BD2"), bfs);
        assertEquals(List.of("POO", "EDD", "AAL", "SOP", "BD1", "BD2", "IS1"), dfs);
        assertNotEquals(bfs, dfs);
        GraphVisit<Asignatura> is1EnDfs = plataforma.recorridoDfs("POO").get(6);
        assertEquals(2, is1EnDfs.depth(), "en DFS IS1 se descubre desde BD1, a profundidad 2");
    }

    @Test
    void cadenaMasCortaUsaLaRutaConMenosPrerrequisitos() {
        assertEquals(List.of("IPR", "POO", "EDD", "AAL"), codigos(plataforma.cadenaMasCorta("IPR", "AAL")));
        assertEquals(List.of("MDI", "AAL"), codigos(plataforma.cadenaMasCorta("MDI", "AAL")));
        assertTrue(plataforma.cadenaMasCorta("IPR", "TOP").isEmpty());
    }

    @Test
    void prerrequisitosAcumuladosDeAnalisisDeAlgoritmos() {
        List<List<Asignatura>> niveles = plataforma.prerrequisitosAcumulados("AAL");
        assertEquals(List.of("MDI", "EDD", "PYE"), codigos(niveles.get(0)));
        assertEquals(List.of("POO", "CIN"), codigos(niveles.get(1)));
        assertEquals(List.of("IPR", "CDI"), codigos(niveles.get(2)));
    }

    @Test
    void prerrequisitoCircularSeRechazaMostrandoElCiclo() {
        PrerrequisitoCircularException e = assertThrows(PrerrequisitoCircularException.class,
                () -> plataforma.registrarPrerrequisito("AAL", "IPR"));
        assertEquals(List.of("IPR", "POO", "EDD", "AAL", "IPR"), codigos(e.getCiclo()));
        assertEquals(22, plataforma.totalPrerrequisitos());
    }

    @Test
    void prerrequisitoEnSemestrePosteriorGeneraAdvertencia() {
        assertTrue(plataforma.registrarPrerrequisito("SOP", "BD1").isPresent());
        assertTrue(plataforma.registrarPrerrequisito("FME", "SOP").isEmpty());
    }

    @Test
    void elPlanActualNoTieneCiclosYTieneOrdenDeEstudio() {
        VerificacionPlan plan = plataforma.verificarPlan();
        assertTrue(plan.esValido());
        assertEquals(23, plan.ordenSugerido().size());
        List<String> orden = codigos(plan.ordenSugerido());
        assertTrue(orden.indexOf("IPR") < orden.indexOf("POO"));
        assertTrue(orden.indexOf("POO") < orden.indexOf("EDD"));
    }

    @Test
    void gruposIndependientesSeparanProgramasYAislada() {
        List<List<Asignatura>> grupos = plataforma.gruposIndependientes();
        // Software (16), la electiva aislada, y Civil partida en dos:
        // {DIB, TOP, GEO, EST} y {QUI, MAT}, que no comparten ningun prerrequisito.
        assertEquals(4, grupos.size());
        assertEquals(16, grupos.get(0).size());
        assertEquals(List.of("ETI"), codigos(grupos.get(1)));
        assertEquals(List.of("DIB", "TOP", "GEO", "EST"), codigos(grupos.get(2)));
        assertEquals(List.of("QUI", "MAT"), codigos(grupos.get(3)));
    }

    private static List<String> codigos(List<? extends ElementoAcademico> elementos) {
        return elementos.stream().map(ElementoAcademico::getCodigo).toList();
    }
}
