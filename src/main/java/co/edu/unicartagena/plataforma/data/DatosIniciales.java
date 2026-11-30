package co.edu.unicartagena.plataforma.data;

import co.edu.unicartagena.plataforma.model.Asignatura;
import co.edu.unicartagena.plataforma.model.Facultad;
import co.edu.unicartagena.plataforma.model.Programa;
import co.edu.unicartagena.plataforma.model.Semestre;
import co.edu.unicartagena.plataforma.model.UnidadAcademica;
import co.edu.unicartagena.plataforma.service.PlataformaEducativa;

/**
 * Datos de demostracion de la Facultad de Ingenieria.
 *
 * <p>Arbol: 40 nodos en 5 niveles (facultad, 2 programas, 6 semestres,
 * 23 asignaturas y 8 unidades); altura 4.</p>
 *
 * <p>Grafo: 23 asignaturas (vertices) y 22 prerrequisitos (aristas). Incluye
 * vertices con varias conexiones (POO, MDI, EDD), rutas alternativas
 * (MDI -> AAL directo o MDI -> EDD -> AAL; POO -> IS1 directo o
 * POO -> BD1 -> IS1), cadenas de mas de dos aristas (IPR -> POO -> EDD -> AAL),
 * una asignatura aislada (ETI) y grupos sin relacion entre si (Software y dos
 * de Civil).</p>
 */
public final class DatosIniciales {

    private DatosIniciales() {
    }

    public static PlataformaEducativa crearPlataforma() {
        PlataformaEducativa p = new PlataformaEducativa(
                new Facultad("FING", "Facultad de Ingeniería", "Campus Piedra de Bolívar"));
        cargarEstructura(p);
        cargarPrerrequisitos(p);
        return p;
    }

    private static void cargarEstructura(PlataformaEducativa p) {
        // Nivel 1: programas
        p.registrarElemento("FING", new Programa("ISW", "Ingeniería de Software", "Distancia"));
        p.registrarElemento("FING", new Programa("ICV", "Ingeniería Civil", "Presencial"));

        // Nivel 2: semestres
        p.registrarElemento("ISW", new Semestre("ISW-S1", "Semestre I", 1));
        p.registrarElemento("ISW", new Semestre("ISW-S2", "Semestre II", 2));
        p.registrarElemento("ISW", new Semestre("ISW-S3", "Semestre III", 3));
        p.registrarElemento("ISW", new Semestre("ISW-S4", "Semestre IV", 4));
        p.registrarElemento("ICV", new Semestre("ICV-S1", "Semestre I", 1));
        p.registrarElemento("ICV", new Semestre("ICV-S2", "Semestre II", 2));

        // Nivel 3: asignaturas de Ingenieria de Software
        p.registrarElemento("ISW-S1", new Asignatura("IPR", "Introducción a la Programación", 3));
        p.registrarElemento("ISW-S1", new Asignatura("CDI", "Cálculo Diferencial", 3));
        p.registrarElemento("ISW-S1", new Asignatura("MDI", "Matemáticas Discretas", 3));
        p.registrarElemento("ISW-S1", new Asignatura("LEC", "Lectura y Escritura Académica", 2));

        p.registrarElemento("ISW-S2", new Asignatura("POO", "Programación Orientada a Objetos", 3));
        p.registrarElemento("ISW-S2", new Asignatura("CIN", "Cálculo Integral", 3));
        p.registrarElemento("ISW-S2", new Asignatura("ALI", "Álgebra Lineal", 3));
        p.registrarElemento("ISW-S2", new Asignatura("FME", "Física Mecánica", 3));

        p.registrarElemento("ISW-S3", new Asignatura("EDD", "Estructuras de Datos", 3));
        p.registrarElemento("ISW-S3", new Asignatura("BD1", "Bases de Datos I", 3));
        p.registrarElemento("ISW-S3", new Asignatura("CVE", "Cálculo Vectorial", 3));
        p.registrarElemento("ISW-S3", new Asignatura("PYE", "Probabilidad y Estadística", 3));

        p.registrarElemento("ISW-S4", new Asignatura("AAL", "Análisis de Algoritmos", 3));
        p.registrarElemento("ISW-S4", new Asignatura("IS1", "Ingeniería de Software I", 3));
        p.registrarElemento("ISW-S4", new Asignatura("BD2", "Bases de Datos II", 3));
        p.registrarElemento("ISW-S4", new Asignatura("SOP", "Sistemas Operativos", 3));
        p.registrarElemento("ISW-S4", new Asignatura("ETI", "Ética Profesional", 2));

        // Nivel 3: asignaturas de Ingenieria Civil
        p.registrarElemento("ICV-S1", new Asignatura("DIB", "Dibujo de Ingeniería", 3));
        p.registrarElemento("ICV-S1", new Asignatura("GEO", "Geometría Descriptiva", 3));
        p.registrarElemento("ICV-S1", new Asignatura("QUI", "Química General", 3));
        p.registrarElemento("ICV-S2", new Asignatura("TOP", "Topografía", 3));
        p.registrarElemento("ICV-S2", new Asignatura("EST", "Estática", 3));
        p.registrarElemento("ICV-S2", new Asignatura("MAT", "Materiales de Construcción", 3));

        // Nivel 4: unidades
        p.registrarElemento("POO", new UnidadAcademica("POO-U1", "Clases y objetos",
                "Atributos, métodos, encapsulamiento"));
        p.registrarElemento("POO", new UnidadAcademica("POO-U2", "Herencia y polimorfismo",
                "Clases abstractas, interfaces"));
        p.registrarElemento("POO", new UnidadAcademica("POO-U3", "Excepciones y colecciones",
                "try/catch, List, Map"));
        p.registrarElemento("EDD", new UnidadAcademica("EDD-U1", "Complejidad y recursividad",
                "Notación O, recursión"));
        p.registrarElemento("EDD", new UnidadAcademica("EDD-U2", "Estructuras lineales",
                "Listas, pilas, colas"));
        p.registrarElemento("EDD", new UnidadAcademica("EDD-U3", "Colecciones de Java",
                "Set, Map, Queue, Deque"));
        p.registrarElemento("EDD", new UnidadAcademica("EDD-U4", "Árboles y grafos",
                "Recorridos, BFS, DFS"));
        p.registrarElemento("TOP", new UnidadAcademica("TOP-U1", "Planimetría",
                "Levantamientos, poligonales"));
    }

    private static void cargarPrerrequisitos(PlataformaEducativa p) {
        // Ingenieria de Software: prerrequisito -> asignatura que habilita
        p.registrarPrerrequisito("IPR", "POO");
        p.registrarPrerrequisito("CDI", "CIN");
        p.registrarPrerrequisito("CDI", "FME");
        p.registrarPrerrequisito("MDI", "ALI");
        p.registrarPrerrequisito("MDI", "EDD");
        p.registrarPrerrequisito("MDI", "AAL");
        p.registrarPrerrequisito("POO", "EDD");
        p.registrarPrerrequisito("POO", "BD1");
        p.registrarPrerrequisito("POO", "IS1");
        p.registrarPrerrequisito("CIN", "CVE");
        p.registrarPrerrequisito("CIN", "PYE");
        p.registrarPrerrequisito("ALI", "CVE");
        p.registrarPrerrequisito("EDD", "AAL");
        p.registrarPrerrequisito("EDD", "SOP");
        p.registrarPrerrequisito("BD1", "BD2");
        p.registrarPrerrequisito("BD1", "IS1");
        p.registrarPrerrequisito("PYE", "AAL");
        p.registrarPrerrequisito("LEC", "IS1");

        // Ingenieria Civil
        p.registrarPrerrequisito("DIB", "TOP");
        p.registrarPrerrequisito("GEO", "TOP");
        p.registrarPrerrequisito("GEO", "EST");
        p.registrarPrerrequisito("QUI", "MAT");
    }
}
