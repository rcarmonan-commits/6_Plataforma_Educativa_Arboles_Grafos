package co.edu.unicartagena.plataforma.tree;

import co.edu.unicartagena.plataforma.model.Asignatura;
import co.edu.unicartagena.plataforma.model.ElementoAcademico;
import co.edu.unicartagena.plataforma.model.Facultad;
import co.edu.unicartagena.plataforma.model.Programa;
import co.edu.unicartagena.plataforma.model.Semestre;
import co.edu.unicartagena.plataforma.model.UnidadAcademica;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TreeTest {

    /*
     * FING
     * ├── SW
     * │   ├── SW-S1
     * │   │   ├── IPR
     * │   │   └── MDI
     * │   └── SW-S2
     * │       └── POO
     * │           ├── POO-U1
     * │           └── POO-U2
     * └── CIV
     *     └── CIV-S1
     */
    private Tree<ElementoAcademico> tree;

    @BeforeEach
    void construir() {
        tree = new Tree<>(new Facultad("FING", "Facultad de Ingenieria", "Piedra de Bolivar"));
        tree.insert("FING", new Programa("SW", "Ingenieria de Software", "Distancia"));
        tree.insert("FING", new Programa("CIV", "Ingenieria Civil", "Presencial"));
        tree.insert("SW", new Semestre("SW-S1", "Semestre I", 1));
        tree.insert("SW", new Semestre("SW-S2", "Semestre II", 2));
        tree.insert("CIV", new Semestre("CIV-S1", "Semestre I", 1));
        tree.insert("SW-S1", new Asignatura("IPR", "Introduccion a la Programacion", 3));
        tree.insert("SW-S1", new Asignatura("MDI", "Matematicas Discretas", 3));
        tree.insert("SW-S2", new Asignatura("POO", "Programacion Orientada a Objetos", 3));
        tree.insert("POO", new UnidadAcademica("POO-U1", "Clases y objetos", "Encapsulamiento"));
        tree.insert("POO", new UnidadAcademica("POO-U2", "Herencia", "Polimorfismo"));
    }

    @Test
    void insertarUbicaElNodoBajoElPadreIndicado() {
        assertEquals(11, tree.size());
        assertEquals("SW-S2", tree.parent("POO").orElseThrow().getCodigo());
        assertEquals(List.of("POO-U1", "POO-U2"), codigos(tree.children("POO")));
    }

    @Test
    void insertarRechazaPadreInexistenteYCodigoRepetido() {
        assertThrows(IllegalArgumentException.class,
                () -> tree.insert("NO-EXISTE", new Asignatura("X", "X", 1)));
        assertThrows(IllegalArgumentException.class,
                () -> tree.insert("SW-S1", new Asignatura("ipr", "Duplicada", 1)));
    }

    @Test
    void buscarEncuentraExistenteYNoInventaInexistente() {
        assertTrue(tree.find("mdi").isPresent());
        assertFalse(tree.find("FIS").isPresent());
    }

    @Test
    void nivelYAltura() {
        assertEquals(0, tree.level("FING"));
        assertEquals(2, tree.level("SW-S1"));
        assertEquals(4, tree.level("POO-U1"));
        assertEquals(4, tree.height());
        assertEquals(2, tree.height("SW-S2"));
        assertEquals(0, tree.height("IPR"));
    }

    @Test
    void laRaizNoTienePadre() {
        assertTrue(tree.parent("FING").isEmpty());
    }

    @Test
    void eliminarBorraTodoElSubarbol() {
        List<ElementoAcademico> removed = tree.remove("SW-S2");
        assertEquals(List.of("SW-S2", "POO", "POO-U1", "POO-U2"), codigos(removed));
        assertEquals(7, tree.size());
        assertFalse(tree.contains("POO-U1"));
        assertEquals(List.of("SW-S1"), codigos(tree.children("SW")));
    }

    @Test
    void moverLlevaElSubarbolYConservaRelaciones() {
        tree.move("POO", "SW-S1");
        assertEquals("SW-S1", tree.parent("POO").orElseThrow().getCodigo());
        assertEquals(List.of("POO-U1", "POO-U2"), codigos(tree.children("POO")));
        assertEquals(3, tree.level("POO"));
    }

    @Test
    void moverDentroDelPropioSubarbolSeRechaza() {
        assertThrows(IllegalArgumentException.class, () -> tree.move("SW", "POO"));
    }

    @Test
    void preordenVisitaElNodoAntesQueSusHijos() {
        assertEquals(List.of("FING", "SW", "SW-S1", "IPR", "MDI", "SW-S2", "POO", "POO-U1", "POO-U2",
                "CIV", "CIV-S1"), codigos(tree.preorder().stream().map(TreeVisit::data).toList()));
    }

    @Test
    void postordenVisitaLosHijosAntesQueElNodo() {
        List<String> orden = codigos(tree.postorder().stream().map(TreeVisit::data).toList());
        assertEquals(List.of("IPR", "MDI", "SW-S1", "POO-U1", "POO-U2", "POO", "SW-S2", "SW",
                "CIV-S1", "CIV", "FING"), orden);
    }

    @Test
    void porNivelesAgrupaPorDistanciaALaRaiz() {
        List<List<ElementoAcademico>> niveles = tree.levelOrder();
        assertEquals(5, niveles.size());
        assertEquals(List.of("FING"), codigos(niveles.get(0)));
        assertEquals(List.of("SW", "CIV"), codigos(niveles.get(1)));
        assertEquals(List.of("SW-S1", "SW-S2", "CIV-S1"), codigos(niveles.get(2)));
        assertEquals(List.of("IPR", "MDI", "POO"), codigos(niveles.get(3)));
        assertEquals(List.of("POO-U1", "POO-U2"), codigos(niveles.get(4)));
    }

    @Test
    void elDibujoMuestraConectoresYJerarquia() {
        String dibujo = TreePrinter.print(tree, ElementoAcademico::getCodigo);
        assertTrue(dibujo.contains("├── SW"));
        assertTrue(dibujo.contains("└── CIV"));
        assertTrue(dibujo.contains("│   │   ├── IPR"));
    }

    private static List<String> codigos(List<ElementoAcademico> elementos) {
        return elementos.stream().map(ElementoAcademico::getCodigo).toList();
    }
}
