package co.edu.unicartagena.plataforma.graph;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GraphTest {

    /*
     *  A -> B -> D -> F
     *  A -> C -> D
     *  C -> E
     *  G (aislado)
     */
    private Graph<String> graph;

    @BeforeEach
    void construir() {
        graph = new Graph<>();
        for (String v : List.of("A", "B", "C", "D", "E", "F", "G")) {
            graph.addVertex(v);
        }
        graph.addEdge("A", "B");
        graph.addEdge("A", "C");
        graph.addEdge("B", "D");
        graph.addEdge("C", "D");
        graph.addEdge("C", "E");
        graph.addEdge("D", "F");
    }

    @Test
    void lasAristasSonDirigidas() {
        assertTrue(graph.hasEdge("A", "B"));
        assertFalse(graph.hasEdge("B", "A"));
        assertEquals(6, graph.edgeCount());
    }

    @Test
    void aristaRepetidaYBucleSeRechazan() {
        assertFalse(graph.addEdge("A", "B"));
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge("A", "A"));
        assertThrows(IllegalArgumentException.class, () -> graph.addEdge("A", "Z"));
    }

    @Test
    void gradosDeEntradaYSalida() {
        assertEquals(2, graph.outDegree("A"));
        assertEquals(0, graph.inDegree("A"));
        assertEquals(2, graph.inDegree("D"));
        assertEquals(List.of("B", "C"), graph.predecessors("D"));
        assertEquals(0, graph.outDegree("G") + graph.inDegree("G"));
    }

    @Test
    void eliminarArista() {
        assertTrue(graph.removeEdge("C", "E"));
        assertFalse(graph.hasEdge("C", "E"));
        assertFalse(graph.removeEdge("C", "E"));
        assertEquals(5, graph.edgeCount());
    }

    @Test
    void eliminarVerticeLimpiaAristasDeEntradaYSalida() {
        int removed = graph.removeVertex("D");
        assertEquals(3, removed);
        assertEquals(3, graph.edgeCount());
        assertFalse(graph.successors("B").contains("D"));
        assertFalse(graph.successors("C").contains("D"));
    }

    @Test
    void bfsAvanzaPorNivelesDeDistancia() {
        assertEquals(List.of(List.of("A"), List.of("B", "C"), List.of("D", "E"), List.of("F")),
                graph.bfsLevels("A"));
    }

    @Test
    void dfsAgotaUnaRamaAntesDeRegresar() {
        List<String> orden = graph.dfs("A").stream().map(GraphVisit::vertex).toList();
        assertEquals(List.of("A", "B", "D", "F", "C", "E"), orden);
        List<String> bfs = graph.bfs("A").stream().map(GraphVisit::vertex).toList();
        assertNotEquals(bfs, orden);
    }

    @Test
    void caminoMasCortoYCaminoInexistente() {
        assertEquals(List.of("A", "B", "D", "F"), graph.shortestPath("A", "F"));
        assertTrue(graph.shortestPath("F", "A").isEmpty());
        assertFalse(graph.hasPath("A", "G"));
    }

    @Test
    void antecesoresPorNiveles() {
        assertEquals(List.of(List.of("D"), List.of("B", "C"), List.of("A")), graph.ancestorsByLevel("F"));
    }

    @Test
    void sinCiclosHayOrdenTopologico() {
        assertFalse(graph.hasCycle());
        List<String> orden = graph.topologicalOrder();
        assertEquals(7, orden.size());
        assertTrue(orden.indexOf("A") < orden.indexOf("D"));
        assertTrue(orden.indexOf("D") < orden.indexOf("F"));
    }

    @Test
    void detectaCicloYNoHayOrdenTopologico() {
        graph.addEdge("F", "A");
        assertEquals(List.of("A", "B", "D", "F", "A"), graph.findCycle());
        assertTrue(graph.topologicalOrder().isEmpty());
    }

    @Test
    void anticipaElCicloQueFormariaUnaArista() {
        // Ya existe A -> B -> D -> F; la arista nueva F -> A cerraria el ciclo.
        assertEquals(List.of("A", "B", "D", "F", "A"), graph.cycleIfAdded("F", "A"));
        assertTrue(graph.cycleIfAdded("A", "F").isEmpty());
    }

    @Test
    void componentesSeparanElVerticeAislado() {
        assertEquals(List.of(List.of("A", "B", "C", "D", "E", "F"), List.of("G")),
                graph.weaklyConnectedComponents().stream()
                        .map(c -> c.stream().sorted().toList()).toList());
    }
}
