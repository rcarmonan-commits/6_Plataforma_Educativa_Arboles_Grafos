package co.edu.unicartagena.plataforma.ui;

import co.edu.unicartagena.plataforma.graph.GraphVisit;
import co.edu.unicartagena.plataforma.model.Asignatura;
import co.edu.unicartagena.plataforma.model.ElementoAcademico;
import co.edu.unicartagena.plataforma.model.Facultad;
import co.edu.unicartagena.plataforma.model.NivelAcademico;
import co.edu.unicartagena.plataforma.model.Programa;
import co.edu.unicartagena.plataforma.model.Semestre;
import co.edu.unicartagena.plataforma.model.UnidadAcademica;
import co.edu.unicartagena.plataforma.service.DibujoSvg;
import co.edu.unicartagena.plataforma.service.ExportadorDiagramas;
import co.edu.unicartagena.plataforma.service.PlataformaEducativa;
import co.edu.unicartagena.plataforma.service.PrerrequisitoCircularException;
import co.edu.unicartagena.plataforma.service.ResultadoEliminacion;
import co.edu.unicartagena.plataforma.service.VerificacionPlan;
import co.edu.unicartagena.plataforma.tree.TreeVisit;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Menu de consola de la plataforma educativa.
 *
 * <p>Solo conversa con el usuario: pide datos, llama a {@link PlataformaEducativa}
 * y muestra el resultado. No contiene logica de arboles ni de grafos.</p>
 */
public class MenuPlataforma {

    private final PlataformaEducativa plataforma;
    private final Consola consola;

    public MenuPlataforma(PlataformaEducativa plataforma, Consola consola) {
        this.plataforma = plataforma;
        this.consola = consola;
    }

    public void iniciar() {
        consola.escribir("""

                ╔══════════════════════════════════════════════════════════════════╗
                ║          PLATAFORMA EDUCATIVA · Universidad de Cartagena         ║
                ║   Estructura académica (árbol) y prerrequisitos (grafo dirigido) ║
                ╚══════════════════════════════════════════════════════════════════╝""");
        consola.nota("Datos cargados: " + plataforma.totalElementos() + " elementos académicos, "
                + plataforma.totalAsignaturas() + " asignaturas y "
                + plataforma.totalPrerrequisitos() + " prerrequisitos.");
        try {
            boolean seguir = true;
            while (seguir) {
                mostrarMenu();
                String opcion = consola.leer("Opción");
                try {
                    seguir = ejecutar(opcion);
                } catch (PrerrequisitoCircularException e) {
                    consola.error("Prerrequisito rechazado: formaría un ciclo.");
                    consola.escribir("      " + cadena(e.getCiclo()));
                    consola.escribir("      Ninguna de esas asignaturas podría cursarse: cada una espera a la anterior.");
                } catch (IllegalArgumentException | IllegalStateException e) {
                    consola.error(e.getMessage());
                }
            }
        } catch (Consola.EntradaTerminadaException e) {
            consola.escribir();
        }
        consola.escribir("Hasta pronto.");
    }

    private void mostrarMenu() {
        consola.escribir("""

                ┌─ ESTRUCTURA ACADÉMICA (árbol general) ──────────────────────────────
                │  1. Registrar programa, semestre, asignatura o unidad
                │  2. Ver la estructura académica completa
                │  3. Buscar un elemento académico por código
                │  4. Modificar datos de un elemento académico
                │  5. Eliminar un elemento académico (con todo su contenido)
                │  6. Consultar el contenido directo de un elemento (hijos)
                │  7. Consultar a qué pertenece un elemento (padre y ruta)
                │  8. Consultar nivel y altura
                │  9. Recorrer la estructura (preorden, postorden, por niveles)
                │ 10. Mover una asignatura a otro semestre
                ├─ RED DE PRERREQUISITOS (grafo dirigido) ────────────────────────────
                │ 11. Registrar asignatura nueva en un semestre y en la red
                │ 12. Registrar prerrequisito entre asignaturas
                │ 13. Eliminar prerrequisito
                │ 14. Retirar asignatura del plan (sale del árbol y de la red)
                │ 15. Consultar prerrequisitos y asignaturas que habilita (grados)
                │ 16. Verificar si una asignatura es prerrequisito directo de otra
                │ 17. Recorrido BFS: asignaturas que se van habilitando por niveles
                │ 18. Recorrido DFS: seguir una cadena de prerrequisitos a fondo
                │ 19. Cadena de prerrequisitos más corta entre dos asignaturas
                │ 20. ¿Qué debo aprobar antes de...? (prerrequisitos acumulados)
                │ 21. Verificar plan de estudios: ciclos y orden sugerido
                │ 22. Grupos de asignaturas sin relación entre sí
                ├─ SISTEMA ───────────────────────────────────────────────────────────
                │ 23. Información completa del sistema
                │ 24. Comparar BFS y DFS desde la misma asignatura
                │ 25. Exportar diagramas del árbol y del grafo (Mermaid)
                │  0. Salir
                └─────────────────────────────────────────────────────────────────────""");
    }

    private boolean ejecutar(String opcion) {
        switch (opcion) {
            case "1" -> registrarElemento();
            case "2" -> verEstructura();
            case "3" -> buscarElemento();
            case "4" -> modificarElemento();
            case "5" -> eliminarElemento(false);
            case "6" -> consultarHijos();
            case "7" -> consultarPadre();
            case "8" -> consultarNivelYAltura();
            case "9" -> recorrerEstructura();
            case "10" -> moverAsignatura();
            case "11" -> registrarAsignatura();
            case "12" -> registrarPrerrequisito();
            case "13" -> eliminarPrerrequisito();
            case "14" -> eliminarElemento(true);
            case "15" -> consultarConexiones();
            case "16" -> verificarConexionDirecta();
            case "17" -> recorridoBfs(consola.leerObligatorio("Asignatura de inicio (código)"));
            case "18" -> recorridoDfs(consola.leerObligatorio("Asignatura de inicio (código)"));
            case "19" -> cadenaMasCorta();
            case "20" -> prerrequisitosAcumulados();
            case "21" -> verificarPlan();
            case "22" -> gruposIndependientes();
            case "23" -> informacionCompleta();
            case "24" -> compararRecorridos();
            case "25" -> exportarDiagramas();
            case "0" -> {
                return false;
            }
            default -> consola.error("Opción no válida.");
        }
        return true;
    }

    /* ================================================================== */
    /* Estructura academica                                                 */
    /* ================================================================== */

    private void registrarElemento() {
        consola.titulo("Registrar en la estructura académica");
        String codigoPadre = consola.leerObligatorio("Código del elemento padre (p. ej. FING, ISW, ISW-S3, EDD)");
        ElementoAcademico padre = plataforma.buscarObligatorio(codigoPadre);
        NivelAcademico nivelHijo = padre.getNivel().nivelHijo();
        if (nivelHijo == null) {
            consola.error("Una unidad es el último nivel: no admite elementos debajo.");
            return;
        }
        consola.nota("Debajo de " + PlataformaEducativa.etiqueta(padre) + " se registra un(a) "
                + nivelHijo.getEtiqueta().toLowerCase() + ".");
        ElementoAcademico nuevo = leerElemento(nivelHijo);
        plataforma.registrarElemento(padre.getCodigo(), nuevo);
        mostrarUbicacion(nuevo);
    }

    private void registrarAsignatura() {
        consola.titulo("Registrar asignatura nueva");
        String codigoSemestre = consola.leerObligatorio("Código del semestre (p. ej. ISW-S4)");
        ElementoAcademico semestre = plataforma.buscarObligatorio(codigoSemestre);
        if (semestre.getNivel() != NivelAcademico.SEMESTRE) {
            consola.error(codigoSemestre + " no es un semestre.");
            return;
        }
        ElementoAcademico nueva = leerElemento(NivelAcademico.ASIGNATURA);
        plataforma.registrarElemento(semestre.getCodigo(), nueva);
        mostrarUbicacion(nueva);
        consola.nota("También quedó como vértice de la red de prerrequisitos (aún sin conexiones).");
    }

    private ElementoAcademico leerElemento(NivelAcademico nivel) {
        String codigo = consola.leerObligatorio("Código nuevo");
        String nombre = consola.leerObligatorio("Nombre");
        return switch (nivel) {
            case PROGRAMA -> new Programa(codigo, nombre, consola.leerObligatorio("Modalidad (Presencial/Distancia)"));
            case SEMESTRE -> new Semestre(codigo, nombre, consola.leerEntero("Número del semestre"));
            case ASIGNATURA -> new Asignatura(codigo, nombre, consola.leerEntero("Créditos"));
            case UNIDAD -> new UnidadAcademica(codigo, nombre, consola.leerObligatorio("Temas"));
            case FACULTAD -> throw new IllegalStateException("La facultad es la raíz y ya existe");
        };
    }

    private void mostrarUbicacion(ElementoAcademico elemento) {
        consola.exito("Registrado: " + PlataformaEducativa.etiqueta(elemento));
        consola.escribir("      Ruta: " + ruta(elemento.getCodigo()));
        consola.escribir("      Nivel " + plataforma.nivel(elemento.getCodigo())
                + ". Así quedó su padre con sus hijos:");
        String codigoPadre = plataforma.padre(elemento.getCodigo()).orElseThrow().getCodigo();
        imprimirSangrado(plataforma.dibujarDesde(codigoPadre));
    }

    private void verEstructura() {
        consola.titulo("Estructura académica");
        imprimirSangrado(plataforma.dibujarEstructura());
        consola.nota(plataforma.totalElementos() + " elementos, altura " + plataforma.altura()
                + ", " + plataforma.hojas().size() + " hojas.");
    }

    private void buscarElemento() {
        consola.titulo("Buscar elemento académico");
        String codigo = consola.leerObligatorio("Código");
        Optional<ElementoAcademico> encontrado = plataforma.buscar(codigo);
        if (encontrado.isEmpty()) {
            consola.error("No existe ningún elemento con el código " + codigo.toUpperCase()
                    + ". La búsqueda recorrió los " + plataforma.totalElementos() + " nodos del árbol.");
            return;
        }
        ElementoAcademico e = encontrado.get();
        consola.exito(PlataformaEducativa.etiqueta(e));
        consola.escribir("      " + e.detalle());
        consola.escribir("      Ruta: " + ruta(e.getCodigo()));
        consola.escribir("      Nivel " + plataforma.nivel(e.getCodigo()) + " · "
                + plataforma.hijos(e.getCodigo()).size() + " hijos directos · altura del subárbol "
                + plataforma.altura(e.getCodigo()));
        if (e instanceof Asignatura) {
            consola.escribir("      Prerrequisitos: " + codigos(plataforma.prerrequisitosDirectos(e.getCodigo()))
                    + " · Habilita: " + codigos(plataforma.asignaturasQueHabilita(e.getCodigo())));
        }
    }

    private void modificarElemento() {
        consola.titulo("Modificar elemento académico");
        String codigo = consola.leerObligatorio("Código");
        ElementoAcademico e = plataforma.buscarObligatorio(codigo);
        consola.escribir("      Actual: " + PlataformaEducativa.etiqueta(e) + " · " + e.detalle());
        consola.nota("Deja vacío lo que no quieras cambiar. El código no se modifica: es la identidad.");
        String nombre = consola.leer("Nombre nuevo");
        String dato = switch (e.getNivel()) {
            case FACULTAD -> consola.leer("Sede nueva");
            case PROGRAMA -> consola.leer("Modalidad nueva");
            case ASIGNATURA -> consola.leer("Créditos nuevos");
            case UNIDAD -> consola.leer("Temas nuevos");
            case SEMESTRE -> "";
        };
        plataforma.modificarElemento(codigo, nombre, dato);
        consola.exito("Modificado: " + PlataformaEducativa.etiqueta(e) + " · " + e.detalle());
        consola.escribir("      Sigue en el mismo lugar: " + ruta(e.getCodigo()) + " con "
                + plataforma.hijos(e.getCodigo()).size() + " hijos.");
    }

    private void eliminarElemento(boolean soloAsignaturas) {
        consola.titulo(soloAsignaturas ? "Retirar asignatura del plan" : "Eliminar elemento académico");
        String codigo = consola.leerObligatorio("Código");
        if (soloAsignaturas) {
            plataforma.asignatura(codigo);
        }
        ResultadoEliminacion previa = plataforma.previsualizarEliminacion(codigo);
        consola.nota("Política: eliminación en cascada. Se eliminará el elemento con todo su contenido:");
        imprimirSangrado(plataforma.dibujarDesde(codigo));
        if (!previa.asignaturasRetiradas().isEmpty()) {
            consola.escribir("      Saldrán de la red " + previa.asignaturasRetiradas().size() + " asignatura(s) "
                    + codigos(previa.asignaturasRetiradas()) + " con " + previa.prerrequisitos()
                    + " prerrequisito(s).");
        }
        if (!consola.confirmar("¿Confirmas la eliminación de " + previa.elementos().size() + " elemento(s)?")) {
            consola.nota("Eliminación cancelada. No se cambió nada.");
            return;
        }
        ResultadoEliminacion r = plataforma.eliminarElemento(codigo);
        consola.exito("Eliminados " + r.elementos().size() + " elementos del árbol, "
                + r.asignaturasRetiradas().size() + " vértices y " + r.prerrequisitos() + " aristas del grafo.");
        consola.escribir("      Ahora: " + plataforma.totalElementos() + " elementos, "
                + plataforma.totalAsignaturas() + " asignaturas, " + plataforma.totalPrerrequisitos()
                + " prerrequisitos.");
    }

    private void consultarHijos() {
        consola.titulo("Contenido directo (hijos)");
        String codigo = consola.leerObligatorio("Código");
        ElementoAcademico e = plataforma.buscarObligatorio(codigo);
        List<ElementoAcademico> hijos = plataforma.hijos(codigo);
        if (hijos.isEmpty()) {
            consola.nota(PlataformaEducativa.etiqueta(e) + " es una hoja: no tiene hijos.");
            return;
        }
        consola.escribir("      " + PlataformaEducativa.etiqueta(e) + " tiene " + hijos.size() + " hijos directos:");
        for (ElementoAcademico hijo : hijos) {
            consola.escribir("        - " + PlataformaEducativa.etiqueta(hijo) + "  ("
                    + plataforma.hijos(hijo.getCodigo()).size() + " hijos)");
        }
    }

    private void consultarPadre() {
        consola.titulo("¿A qué pertenece?");
        String codigo = consola.leerObligatorio("Código");
        ElementoAcademico e = plataforma.buscarObligatorio(codigo);
        Optional<ElementoAcademico> padre = plataforma.padre(codigo);
        if (padre.isEmpty()) {
            consola.nota(PlataformaEducativa.etiqueta(e) + " es la raíz: no pertenece a nada.");
            return;
        }
        consola.exito(e.getCodigo() + " pertenece directamente a " + PlataformaEducativa.etiqueta(padre.get()));
        consola.escribir("      Ruta desde la raíz: " + ruta(codigo));
    }

    private void consultarNivelYAltura() {
        consola.titulo("Nivel y altura");
        consola.escribir("      Altura del árbol completo: " + plataforma.altura()
                + " (aristas del camino más largo desde la facultad hasta una hoja).");
        String codigos = consola.leer("Códigos a consultar, separados por coma (p. ej. FING,ISW-S3,EDD,EDD-U4)");
        for (String codigo : codigos.split(",")) {
            if (codigo.isBlank()) {
                continue;
            }
            ElementoAcademico e = plataforma.buscarObligatorio(codigo.trim());
            consola.escribir(String.format("      %-38s nivel %d · altura de su subárbol %d",
                    PlataformaEducativa.etiqueta(e), plataforma.nivel(e.getCodigo()),
                    plataforma.altura(e.getCodigo())));
        }
        consola.nota("Nivel = aristas desde la raíz (la facultad es nivel 0). Una hoja tiene altura 0.");
    }

    private void recorrerEstructura() {
        consola.titulo("Recorridos del árbol");
        String tipo = consola.leer("a) Preorden  b) Postorden  c) Por niveles  d) Los tres").toLowerCase();
        if (tipo.equals("a") || tipo.equals("d")) {
            consola.escribir("\n  PREORDEN (profundidad): el nodo y después cada hijo completo.");
            imprimirVisitas(plataforma.recorridoPreorden());
        }
        if (tipo.equals("b") || tipo.equals("d")) {
            consola.escribir("\n  POSTORDEN (profundidad): primero todo el contenido y al final el nodo.");
            imprimirVisitas(plataforma.recorridoPostorden());
        }
        if (tipo.equals("c") || tipo.equals("d")) {
            consola.escribir("\n  POR NIVELES (anchura, con cola): todo un nivel antes que el siguiente.");
            List<List<ElementoAcademico>> niveles = plataforma.recorridoPorNiveles();
            for (int i = 0; i < niveles.size(); i++) {
                consola.escribir("    Nivel " + i + " (" + niveles.get(i).size() + "): "
                        + codigos(niveles.get(i)));
            }
        }
    }

    private void imprimirVisitas(List<TreeVisit<ElementoAcademico>> visitas) {
        int paso = 1;
        for (TreeVisit<ElementoAcademico> visita : visitas) {
            consola.escribir(String.format("    %2d. [nivel %d] %s%s", paso++, visita.level(),
                    "  ".repeat(visita.level()), PlataformaEducativa.etiqueta(visita.data())));
        }
    }

    private void moverAsignatura() {
        consola.titulo("Mover asignatura de semestre");
        String codigo = consola.leerObligatorio("Código de la asignatura");
        Asignatura asignatura = plataforma.asignatura(codigo);
        consola.escribir("      Hoy está en: " + ruta(codigo));
        String destino = consola.leerObligatorio("Código del semestre destino");
        plataforma.moverElemento(codigo, destino);
        consola.exito("Movida. Ahora: " + ruta(codigo));
        consola.escribir("      Conserva sus " + plataforma.hijos(codigo).size() + " unidades y sus prerrequisitos: "
                + codigos(plataforma.prerrequisitosDirectos(asignatura.getCodigo())));
    }

    /* ================================================================== */
    /* Red de prerrequisitos                                                */
    /* ================================================================== */

    private void registrarPrerrequisito() {
        consola.titulo("Registrar prerrequisito");
        consola.nota("Se crea la arista dirigida PRERREQUISITO -> ASIGNATURA.");
        String pre = consola.leerObligatorio("Código del prerrequisito (se aprueba primero)");
        String asig = consola.leerObligatorio("Código de la asignatura que lo exige");
        Optional<String> advertencia = plataforma.registrarPrerrequisito(pre, asig);
        consola.exito(pre.toUpperCase() + " -> " + asig.toUpperCase() + " registrado.");
        advertencia.ifPresent(consola::nota);
        consola.escribir("      " + asig.toUpperCase() + " ahora exige: "
                + codigos(plataforma.prerrequisitosDirectos(asig)));
    }

    private void eliminarPrerrequisito() {
        consola.titulo("Eliminar prerrequisito");
        String pre = consola.leerObligatorio("Código del prerrequisito");
        String asig = consola.leerObligatorio("Código de la asignatura");
        if (plataforma.eliminarPrerrequisito(pre, asig)) {
            consola.exito("Eliminado " + pre.toUpperCase() + " -> " + asig.toUpperCase() + ".");
            consola.escribir("      " + asig.toUpperCase() + " ahora exige: "
                    + codigos(plataforma.prerrequisitosDirectos(asig)));
        } else {
            consola.error(pre.toUpperCase() + " no era prerrequisito directo de " + asig.toUpperCase() + ".");
        }
    }

    private void consultarConexiones() {
        consola.titulo("Conexiones de una asignatura");
        String codigo = consola.leerObligatorio("Código de la asignatura");
        Asignatura a = plataforma.asignatura(codigo);
        consola.escribir("      " + PlataformaEducativa.etiqueta(a) + " · " + ruta(codigo));
        consola.escribir("      Exige (aristas de entrada, grado de entrada " + plataforma.gradoEntrada(codigo)
                + "): " + nombres(plataforma.prerrequisitosDirectos(codigo)));
        consola.escribir("      Habilita (aristas de salida, grado de salida " + plataforma.gradoSalida(codigo)
                + "): " + nombres(plataforma.asignaturasQueHabilita(codigo)));
        if (plataforma.gradoEntrada(codigo) + plataforma.gradoSalida(codigo) == 0) {
            consola.nota("Vértice aislado: no exige ni habilita ninguna asignatura.");
        }
    }

    private void verificarConexionDirecta() {
        consola.titulo("¿Prerrequisito directo?");
        String a = consola.leerObligatorio("Asignatura A (código)");
        String b = consola.leerObligatorio("Asignatura B (código)");
        if (plataforma.esPrerrequisitoDirecto(a, b)) {
            consola.exito("Sí: existe la arista " + a.toUpperCase() + " -> " + b.toUpperCase()
                    + ". " + a.toUpperCase() + " es prerrequisito directo de " + b.toUpperCase() + ".");
        } else {
            consola.error("No existe la arista " + a.toUpperCase() + " -> " + b.toUpperCase() + ".");
            List<Asignatura> cadena = plataforma.cadenaMasCorta(a, b);
            if (!cadena.isEmpty()) {
                consola.nota("Pero sí hay una cadena indirecta: " + cadena(cadena));
            }
            if (plataforma.esPrerrequisitoDirecto(b, a)) {
                consola.nota("La arista existe en el sentido contrario: " + b.toUpperCase() + " -> "
                        + a.toUpperCase() + ".");
            }
        }
    }

    private void recorridoBfs(String codigo) {
        consola.titulo("BFS desde " + codigo.toUpperCase());
        consola.nota("Cola FIFO: primero todo lo que se habilita directamente, después lo que habilitan esas...");
        List<GraphVisit<Asignatura>> visitas = plataforma.recorridoBfs(codigo);
        int nivel = -1;
        int paso = 1;
        for (GraphVisit<Asignatura> v : visitas) {
            if (v.depth() != nivel) {
                nivel = v.depth();
                consola.escribir("    Nivel " + nivel + (nivel == 0 ? " (inicio)" : " (a " + nivel
                        + " prerrequisito(s) de distancia)"));
            }
            consola.escribir(String.format("      %2d. %s%s", paso++, PlataformaEducativa.etiqueta(v.vertex()),
                    v.from() == null ? "" : "   <- descubierta desde " + v.from().getCodigo()));
        }
        consola.nota("Visitadas " + visitas.size() + " de " + plataforma.totalAsignaturas() + " asignaturas.");
    }

    private void recorridoDfs(String codigo) {
        consola.titulo("DFS desde " + codigo.toUpperCase());
        consola.nota("Recursivo: baja por el primer vecino no visitado hasta el final y luego regresa.");
        List<GraphVisit<Asignatura>> visitas = plataforma.recorridoDfs(codigo);
        int paso = 1;
        for (GraphVisit<Asignatura> v : visitas) {
            consola.escribir(String.format("      %2d. %s%s%s", paso++, "   ".repeat(v.depth()),
                    PlataformaEducativa.etiqueta(v.vertex()),
                    v.from() == null ? "" : "   <- desde " + v.from().getCodigo() + ", profundidad " + v.depth()));
        }
        consola.nota("Visitadas " + visitas.size() + " de " + plataforma.totalAsignaturas() + " asignaturas.");
    }

    private void compararRecorridos() {
        String codigo = consola.leerObligatorio("Asignatura de inicio (código)");
        List<GraphVisit<Asignatura>> bfs = plataforma.recorridoBfs(codigo);
        List<GraphVisit<Asignatura>> dfs = plataforma.recorridoDfs(codigo);
        consola.titulo("BFS vs DFS desde " + codigo.toUpperCase());
        consola.escribir(String.format("      %-4s %-26s %-26s", "Paso", "BFS (cola, por niveles)",
                "DFS (recursión, por ramas)"));
        for (int i = 0; i < Math.max(bfs.size(), dfs.size()); i++) {
            String b = i < bfs.size() ? bfs.get(i).vertex().getCodigo() + " (distancia " + bfs.get(i).depth() + ")" : "";
            String d = i < dfs.size() ? dfs.get(i).vertex().getCodigo() + " (profundidad " + dfs.get(i).depth() + ")" : "";
            String marca = i < bfs.size() && i < dfs.size()
                    && !bfs.get(i).vertex().equals(dfs.get(i).vertex()) ? "  <- difieren" : "";
            consola.escribir(String.format("      %4d %-26s %-26s%s", i + 1, b, d, marca));
        }
        consola.nota("Visitan las mismas asignaturas (las alcanzables) pero en distinto orden.");
    }

    private void cadenaMasCorta() {
        consola.titulo("Cadena de prerrequisitos más corta");
        String desde = consola.leerObligatorio("Desde (código)");
        String hasta = consola.leerObligatorio("Hasta (código)");
        List<Asignatura> cadena = plataforma.cadenaMasCorta(desde, hasta);
        if (cadena.isEmpty()) {
            consola.error("No hay ninguna cadena de prerrequisitos de " + desde.toUpperCase() + " a "
                    + hasta.toUpperCase() + ": BFS terminó sin alcanzarla.");
            return;
        }
        consola.exito(cadena(cadena) + "   (" + (cadena.size() - 1) + " prerrequisito(s))");
        for (Asignatura a : cadena) {
            consola.escribir("        " + PlataformaEducativa.etiqueta(a) + " · "
                    + plataforma.semestreDe(a).map(Semestre::getNombre).orElse("?"));
        }
    }

    private void prerrequisitosAcumulados() {
        consola.titulo("¿Qué debo aprobar antes?");
        String codigo = consola.leerObligatorio("Asignatura (código)");
        Asignatura objetivo = plataforma.asignatura(codigo);
        List<List<Asignatura>> niveles = plataforma.prerrequisitosAcumulados(codigo);
        if (niveles.isEmpty()) {
            consola.nota(PlataformaEducativa.etiqueta(objetivo) + " no tiene prerrequisitos.");
            return;
        }
        int total = 0;
        for (int i = 0; i < niveles.size(); i++) {
            consola.escribir("      A " + (i + 1) + " paso(s): " + niveles.get(i).stream()
                    .map(a -> a.getCodigo() + " (" + plataforma.semestreDe(a).map(Semestre::getNombre).orElse("?") + ")")
                    .collect(Collectors.joining(", ")));
            total += niveles.get(i).size();
        }
        consola.nota("En total " + total + " asignaturas antes de " + objetivo.getCodigo()
                + " (BFS sobre las aristas en sentido contrario).");
    }

    private void verificarPlan() {
        consola.titulo("Verificar plan de estudios");
        VerificacionPlan plan = plataforma.verificarPlan();
        if (!plan.esValido()) {
            consola.error("El plan tiene un prerrequisito circular: " + cadena(plan.ciclo()));
            return;
        }
        consola.exito("Sin ciclos (DFS de tres colores). Orden de estudio sugerido (orden topológico):");
        int paso = 1;
        for (Asignatura a : plan.ordenSugerido()) {
            consola.escribir(String.format("      %2d. %-45s %s", paso++, PlataformaEducativa.etiqueta(a),
                    plataforma.programaDe(a).map(ElementoAcademico::getCodigo).orElse("?") + " · "
                            + plataforma.semestreDe(a).map(Semestre::getNombre).orElse("?")));
        }
    }

    private void gruposIndependientes() {
        consola.titulo("Grupos de asignaturas sin relación entre sí");
        List<List<Asignatura>> grupos = plataforma.gruposIndependientes();
        for (int i = 0; i < grupos.size(); i++) {
            consola.escribir("      Grupo " + (i + 1) + " (" + grupos.get(i).size() + "): " + codigos(grupos.get(i)));
        }
        consola.nota("Componentes conexos ignorando la dirección: entre grupos no hay ningún prerrequisito.");
    }

    /* ================================================================== */
    /* Sistema                                                              */
    /* ================================================================== */

    private void informacionCompleta() {
        consola.titulo("Información completa del sistema");
        consola.escribir("  ÁRBOL (estructura académica)");
        consola.escribir("      Raíz: " + PlataformaEducativa.etiqueta(plataforma.recorridoPreorden().get(0).data()));
        consola.escribir("      Elementos: " + plataforma.totalElementos() + " · Altura: " + plataforma.altura()
                + " · Hojas: " + plataforma.hojas().size());
        List<List<ElementoAcademico>> niveles = plataforma.recorridoPorNiveles();
        for (int i = 0; i < niveles.size(); i++) {
            consola.escribir("      Nivel " + i + ": " + niveles.get(i).size() + " elemento(s)");
        }
        imprimirSangrado(plataforma.dibujarEstructura());

        consola.escribir("  GRAFO (red de prerrequisitos): dirigido, no ponderado");
        consola.escribir("      Vértices: " + plataforma.totalAsignaturas() + " · Aristas: "
                + plataforma.totalPrerrequisitos());
        consola.escribir("      Lista de adyacencia (Map<Asignatura, List<Asignatura>>):");
        for (Map.Entry<Asignatura, List<Asignatura>> e : plataforma.listaAdyacencia().entrySet()) {
            consola.escribir(String.format("        %-4s -> %s", e.getKey().getCodigo(), codigos(e.getValue())));
        }
        consola.escribir(String.format("      %-5s %-36s %-18s %8s %7s", "Cód.", "Asignatura", "Semestre",
                "Entrada", "Salida"));
        for (Asignatura a : plataforma.asignaturas()) {
            consola.escribir(String.format("      %-5s %-36s %-18s %8d %7d", a.getCodigo(), a.getNombre(),
                    plataforma.programaDe(a).map(ElementoAcademico::getCodigo).orElse("?") + " "
                            + plataforma.semestreDe(a).map(Semestre::getNombre).orElse("?"),
                    plataforma.gradoEntrada(a.getCodigo()), plataforma.gradoSalida(a.getCodigo())));
        }
        VerificacionPlan plan = plataforma.verificarPlan();
        consola.escribir("      Ciclos: " + (plan.esValido() ? "ninguno" : cadena(plan.ciclo()))
                + " · Grupos independientes: " + plataforma.gruposIndependientes().size());
    }

    private void exportarDiagramas() {
        consola.titulo("Exportar diagramas");
        Path carpeta = Path.of("diagramas");
        try {
            Files.createDirectories(carpeta);
            Path arbol = carpeta.resolve("arbol.mmd");
            Path grafo = carpeta.resolve("grafo.mmd");
            Files.writeString(arbol, ExportadorDiagramas.arbolMermaid(plataforma), StandardCharsets.UTF_8);
            Files.writeString(grafo, ExportadorDiagramas.grafoMermaid(plataforma), StandardCharsets.UTF_8);
            Path arbolSvg = carpeta.resolve("arbol.svg");
            Path grafoSvg = carpeta.resolve("grafo.svg");
            Files.writeString(arbolSvg, DibujoSvg.arbol(plataforma), StandardCharsets.UTF_8);
            Files.writeString(grafoSvg, DibujoSvg.grafo(plataforma), StandardCharsets.UTF_8);
            consola.exito("Generados en " + carpeta.toAbsolutePath() + ":");
            consola.escribir("      arbol.svg y grafo.svg   imágenes listas para abrir en el navegador");
            consola.escribir("      arbol.mmd y grafo.mmd   fuente Mermaid (https://mermaid.live)");
            consola.nota("Las imágenes reflejan el estado actual: si se modifica la estructura, cambian.");
        } catch (IOException e) {
            consola.error("No se pudieron escribir los diagramas: " + e.getMessage());
        }
    }

    /* ================================================================== */
    /* Apoyo                                                                */
    /* ================================================================== */

    private String ruta(String codigo) {
        return plataforma.rutaJerarquica(codigo).stream()
                .map(ElementoAcademico::getCodigo)
                .collect(Collectors.joining(" > "));
    }

    private static String cadena(List<Asignatura> asignaturas) {
        return asignaturas.stream().map(Asignatura::getCodigo).collect(Collectors.joining(" -> "));
    }

    private static String codigos(List<? extends ElementoAcademico> elementos) {
        return elementos.isEmpty() ? "(ninguna)"
                : elementos.stream().map(ElementoAcademico::getCodigo).collect(Collectors.joining(", ", "[", "]"));
    }

    private static String nombres(List<Asignatura> asignaturas) {
        return asignaturas.isEmpty() ? "(ninguna)"
                : asignaturas.stream().map(Asignatura::toString).collect(Collectors.joining("; "));
    }

    private void imprimirSangrado(String bloque) {
        for (String linea : bloque.split("\\R")) {
            consola.escribir("    " + linea);
        }
    }
}
