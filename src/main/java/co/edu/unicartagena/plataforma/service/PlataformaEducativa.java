package co.edu.unicartagena.plataforma.service;

import co.edu.unicartagena.plataforma.graph.Graph;
import co.edu.unicartagena.plataforma.graph.GraphVisit;
import co.edu.unicartagena.plataforma.model.Asignatura;
import co.edu.unicartagena.plataforma.model.ElementoAcademico;
import co.edu.unicartagena.plataforma.model.Facultad;
import co.edu.unicartagena.plataforma.model.NivelAcademico;
import co.edu.unicartagena.plataforma.model.Programa;
import co.edu.unicartagena.plataforma.model.Semestre;
import co.edu.unicartagena.plataforma.model.UnidadAcademica;
import co.edu.unicartagena.plataforma.tree.Tree;
import co.edu.unicartagena.plataforma.tree.TreeNode;
import co.edu.unicartagena.plataforma.tree.TreePrinter;
import co.edu.unicartagena.plataforma.tree.TreeVisit;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Logica de la plataforma: une el arbol de la estructura academica con el grafo
 * de prerrequisitos y mantiene ambos consistentes.
 *
 * <p>La regla de integracion es que el grafo solo contiene asignaturas que
 * existen en el arbol, y son <b>el mismo objeto</b>: registrar una asignatura en
 * un semestre la agrega como vertice; eliminarla (o eliminar el semestre o el
 * programa que la contiene) la retira del grafo con todos sus prerrequisitos.</p>
 */
public class PlataformaEducativa {

    private final Tree<ElementoAcademico> estructura;
    private final Graph<Asignatura> prerrequisitos = new Graph<>();

    public PlataformaEducativa(Facultad facultad) {
        this.estructura = new Tree<>(facultad);
    }

    /* ================================================================== */
    /* Estructura academica (arbol)                                         */
    /* ================================================================== */

    /**
     * Registra un elemento debajo de su padre. Se valida la jerarquia: un
     * programa solo cuelga de la facultad, un semestre de un programa, etc.
     * Si es una asignatura, tambien entra como vertice al grafo.
     */
    public void registrarElemento(String codigoPadre, ElementoAcademico elemento) {
        ElementoAcademico padre = buscarObligatorio(codigoPadre);
        if (!padre.getNivel().admiteHijo(elemento.getNivel())) {
            NivelAcademico esperado = padre.getNivel().nivelHijo();
            throw new IllegalArgumentException("Un(a) " + padre.getNivel().getEtiqueta().toLowerCase()
                    + (esperado == null ? " no admite elementos debajo"
                    : " solo puede contener elementos de tipo " + esperado.getEtiqueta().toLowerCase()));
        }
        estructura.insert(codigoPadre, elemento);
        if (elemento instanceof Asignatura asignatura) {
            prerrequisitos.addVertex(asignatura);
        }
    }

    public Optional<ElementoAcademico> buscar(String codigo) {
        return estructura.find(codigo).map(TreeNode::getData);
    }

    public ElementoAcademico buscarObligatorio(String codigo) {
        return buscar(codigo).orElseThrow(
                () -> new IllegalArgumentException("No existe ningun elemento con el codigo " + codigo));
    }

    /**
     * Modifica los datos de un elemento sin tocar sus relaciones: el nodo sigue en
     * el mismo lugar, con los mismos hijos, y si es asignatura conserva sus
     * prerrequisitos, porque el grafo apunta al mismo objeto. El codigo no se
     * modifica nunca, es la identidad.
     *
     * @param nuevoNombre nombre nuevo, o vacio para no cambiarlo
     * @param nuevoDato   dato propio del tipo (sede, modalidad, creditos o temas), o vacio
     */
    public ElementoAcademico modificarElemento(String codigo, String nuevoNombre, String nuevoDato) {
        ElementoAcademico elemento = buscarObligatorio(codigo);
        if (nuevoNombre != null && !nuevoNombre.isBlank()) {
            elemento.setNombre(nuevoNombre);
        }
        if (nuevoDato != null && !nuevoDato.isBlank()) {
            String dato = nuevoDato.trim();
            if (elemento instanceof Facultad facultad) {
                facultad.setSede(dato);
            } else if (elemento instanceof Programa programa) {
                programa.setModalidad(dato);
            } else if (elemento instanceof Asignatura asignatura) {
                asignatura.setCreditos(entero(dato, "creditos"));
            } else if (elemento instanceof UnidadAcademica unidad) {
                unidad.setTemas(dato);
            } else {
                throw new IllegalArgumentException("El numero de un semestre no se modifica");
            }
        }
        return elemento;
    }

    /** Lo que se eliminaria si se confirma la eliminacion de {@code codigo}. */
    public ResultadoEliminacion previsualizarEliminacion(String codigo) {
        validarNoEsRaiz(codigo);
        List<ElementoAcademico> elementos = subarbol(codigo);
        List<Asignatura> asignaturas = asignaturasDe(elementos);
        int aristas = 0;
        for (Asignatura asignatura : asignaturas) {
            aristas += prerrequisitos.outDegree(asignatura);
            for (Asignatura predecesor : prerrequisitos.predecessors(asignatura)) {
                if (!asignaturas.contains(predecesor)) {
                    aristas++;
                }
            }
        }
        return new ResultadoEliminacion(elementos, asignaturas, aristas);
    }

    /**
     * Politica de eliminacion: en cascada. Se elimina el elemento con todo su
     * contenido (un semestre se lleva sus asignaturas y estas sus unidades), y
     * cada asignatura eliminada sale del grafo con sus prerrequisitos de entrada
     * y de salida. La facultad (raiz) no se puede eliminar.
     */
    public ResultadoEliminacion eliminarElemento(String codigo) {
        validarNoEsRaiz(codigo);
        List<ElementoAcademico> eliminados = estructura.remove(codigo);
        List<Asignatura> asignaturas = asignaturasDe(eliminados);
        int aristas = 0;
        for (Asignatura asignatura : asignaturas) {
            aristas += prerrequisitos.removeVertex(asignatura);
        }
        return new ResultadoEliminacion(eliminados, asignaturas, aristas);
    }

    /**
     * Cambia un elemento de padre respetando la jerarquia; el caso tipico es pasar
     * una asignatura a otro semestre. Sus unidades y sus prerrequisitos se
     * conservan.
     */
    public void moverElemento(String codigo, String codigoNuevoPadre) {
        ElementoAcademico elemento = buscarObligatorio(codigo);
        ElementoAcademico nuevoPadre = buscarObligatorio(codigoNuevoPadre);
        if (!nuevoPadre.getNivel().admiteHijo(elemento.getNivel())) {
            throw new IllegalArgumentException(elemento.getNivel().getEtiqueta() + " no puede quedar dentro de "
                    + nuevoPadre.getNivel().getEtiqueta().toLowerCase());
        }
        estructura.move(codigo, codigoNuevoPadre);
    }

    public List<ElementoAcademico> hijos(String codigo) {
        return estructura.children(codigo);
    }

    public Optional<ElementoAcademico> padre(String codigo) {
        return estructura.parent(codigo);
    }

    /** Ruta desde la facultad hasta el elemento: Facultad > Programa > Semestre > ... */
    public List<ElementoAcademico> rutaJerarquica(String codigo) {
        return estructura.pathFromRoot(codigo);
    }

    public int nivel(String codigo) {
        return estructura.level(codigo);
    }

    public int altura() {
        return estructura.height();
    }

    public int altura(String codigo) {
        return estructura.height(codigo);
    }

    public List<TreeVisit<ElementoAcademico>> recorridoPreorden() {
        return estructura.preorder();
    }

    public List<TreeVisit<ElementoAcademico>> recorridoPostorden() {
        return estructura.postorder();
    }

    public List<List<ElementoAcademico>> recorridoPorNiveles() {
        return estructura.levelOrder();
    }

    public String dibujarEstructura() {
        return TreePrinter.print(estructura, PlataformaEducativa::etiqueta);
    }

    public String dibujarDesde(String codigo) {
        TreeNode<ElementoAcademico> nodo = estructura.find(codigo)
                .orElseThrow(() -> new IllegalArgumentException("No existe el elemento " + codigo));
        return TreePrinter.print(nodo, PlataformaEducativa::etiqueta);
    }

    public int totalElementos() {
        return estructura.size();
    }

    public List<ElementoAcademico> hojas() {
        return estructura.leaves();
    }

    /* ================================================================== */
    /* Prerrequisitos (grafo)                                               */
    /* ================================================================== */

    /** Busca una asignatura en el arbol; falla si el codigo es de otro nivel. */
    public Asignatura asignatura(String codigo) {
        ElementoAcademico elemento = buscarObligatorio(codigo);
        if (!(elemento instanceof Asignatura asignatura)) {
            throw new IllegalArgumentException(codigo + " es un(a) "
                    + elemento.getNivel().getEtiqueta().toLowerCase() + ", no una asignatura");
        }
        return asignatura;
    }

    /**
     * Registra que {@code codigoPrerrequisito} debe aprobarse antes de
     * {@code codigoAsignatura}: arista {@code prerrequisito -> asignatura}.
     *
     * <p>Antes de agregarla se comprueba que no cierre un ciclo; si lo cierra se
     * rechaza mostrando el ciclo. Ademas, con la ayuda del arbol, se advierte si
     * el prerrequisito esta en un semestre igual o posterior.</p>
     *
     * @return advertencia sobre los semestres, o vacio si todo es coherente
     * @throws PrerrequisitoCircularException si la arista crearia un ciclo
     */
    public Optional<String> registrarPrerrequisito(String codigoPrerrequisito, String codigoAsignatura) {
        Asignatura prerrequisito = asignatura(codigoPrerrequisito);
        Asignatura destino = asignatura(codigoAsignatura);
        if (prerrequisitos.hasEdge(prerrequisito, destino)) {
            throw new IllegalArgumentException(prerrequisito.getCodigo() + " ya es prerrequisito de "
                    + destino.getCodigo());
        }
        List<Asignatura> ciclo = prerrequisitos.cycleIfAdded(prerrequisito, destino);
        if (!ciclo.isEmpty()) {
            throw new PrerrequisitoCircularException(ciclo);
        }
        prerrequisitos.addEdge(prerrequisito, destino);
        return advertenciaDeSemestres(prerrequisito, destino);
    }

    public boolean eliminarPrerrequisito(String codigoPrerrequisito, String codigoAsignatura) {
        return prerrequisitos.removeEdge(asignatura(codigoPrerrequisito), asignatura(codigoAsignatura));
    }

    /** Conexion directa: ¿{@code a} es prerrequisito inmediato de {@code b}? */
    public boolean esPrerrequisitoDirecto(String codigoA, String codigoB) {
        return prerrequisitos.hasEdge(asignatura(codigoA), asignatura(codigoB));
    }

    /** Aristas de entrada: lo que hay que aprobar justo antes. */
    public List<Asignatura> prerrequisitosDirectos(String codigo) {
        return prerrequisitos.predecessors(asignatura(codigo));
    }

    /** Aristas de salida: asignaturas que se habilitan al aprobar esta. */
    public List<Asignatura> asignaturasQueHabilita(String codigo) {
        return prerrequisitos.successors(asignatura(codigo));
    }

    public int gradoEntrada(String codigo) {
        return prerrequisitos.inDegree(asignatura(codigo));
    }

    public int gradoSalida(String codigo) {
        return prerrequisitos.outDegree(asignatura(codigo));
    }

    /** BFS: asignaturas que se van habilitando, por distancia en semestres de cadena. */
    public List<GraphVisit<Asignatura>> recorridoBfs(String codigo) {
        return prerrequisitos.bfs(asignatura(codigo));
    }

    /** DFS: sigue una cadena de prerrequisitos hasta el final antes de regresar. */
    public List<GraphVisit<Asignatura>> recorridoDfs(String codigo) {
        return prerrequisitos.dfs(asignatura(codigo));
    }

    /** Cadena de prerrequisitos mas corta que lleva de una asignatura a otra. */
    public List<Asignatura> cadenaMasCorta(String desde, String hasta) {
        return prerrequisitos.shortestPath(asignatura(desde), asignatura(hasta));
    }

    /** Todo lo que hay que aprobar antes de una asignatura, por niveles de cercania. */
    public List<List<Asignatura>> prerrequisitosAcumulados(String codigo) {
        return prerrequisitos.ancestorsByLevel(asignatura(codigo));
    }

    /** Ciclos y orden de estudio sugerido para todo el plan. */
    public VerificacionPlan verificarPlan() {
        return new VerificacionPlan(prerrequisitos.findCycle(), prerrequisitos.topologicalOrder());
    }

    public List<List<Asignatura>> gruposIndependientes() {
        return prerrequisitos.weaklyConnectedComponents();
    }

    public List<Asignatura> asignaturas() {
        return new ArrayList<>(prerrequisitos.vertices());
    }

    /** La lista de adyacencia tal como esta guardada en el grafo. */
    public Map<Asignatura, List<Asignatura>> listaAdyacencia() {
        return prerrequisitos.adjacencyView();
    }

    public int totalAsignaturas() {
        return prerrequisitos.vertexCount();
    }

    public int totalPrerrequisitos() {
        return prerrequisitos.edgeCount();
    }

    /** Semestre al que pertenece una asignatura, consultando su padre en el arbol. */
    public Optional<Semestre> semestreDe(Asignatura asignatura) {
        return estructura.parent(asignatura.getCodigo())
                .filter(Semestre.class::isInstance)
                .map(Semestre.class::cast);
    }

    /** Programa al que pertenece una asignatura (abuelo en el arbol). */
    public Optional<Programa> programaDe(Asignatura asignatura) {
        return estructura.pathFromRoot(asignatura.getCodigo()).stream()
                .filter(Programa.class::isInstance)
                .map(Programa.class::cast)
                .findFirst();
    }

    /* ================================================================== */
    /* Apoyo                                                                */
    /* ================================================================== */

    /** Etiqueta de un elemento para dibujos y listados: "[Tipo] CODIGO - Nombre". */
    public static String etiqueta(ElementoAcademico e) {
        return "[" + e.getNivel().getEtiqueta() + "] " + e;
    }

    private Optional<String> advertenciaDeSemestres(Asignatura prerrequisito, Asignatura destino) {
        Optional<Programa> programaPre = programaDe(prerrequisito);
        Optional<Programa> programaDestino = programaDe(destino);
        if (!programaPre.equals(programaDestino)) {
            return Optional.of("Atencion: " + prerrequisito.getCodigo() + " y " + destino.getCodigo()
                    + " pertenecen a programas distintos.");
        }
        Optional<Semestre> semestrePre = semestreDe(prerrequisito);
        Optional<Semestre> semestreDestino = semestreDe(destino);
        if (semestrePre.isPresent() && semestreDestino.isPresent()
                && semestrePre.get().getNumero() >= semestreDestino.get().getNumero()) {
            return Optional.of("Atencion: " + prerrequisito.getCodigo() + " esta en el semestre "
                    + semestrePre.get().getNumero() + " y " + destino.getCodigo() + " en el "
                    + semestreDestino.get().getNumero() + "; el prerrequisito deberia ir en un semestre anterior.");
        }
        return Optional.empty();
    }

    private void validarNoEsRaiz(String codigo) {
        ElementoAcademico elemento = buscarObligatorio(codigo);
        if (estructura.parent(elemento.getCodigo()).isEmpty()) {
            throw new IllegalArgumentException("La facultad es la raiz de la estructura y no se puede eliminar");
        }
    }

    private List<ElementoAcademico> subarbol(String codigo) {
        List<ElementoAcademico> resultado = new ArrayList<>();
        recolectar(estructura.find(codigo).orElseThrow(), resultado);
        return resultado;
    }

    private void recolectar(TreeNode<ElementoAcademico> nodo, List<ElementoAcademico> resultado) {
        resultado.add(nodo.getData());
        for (TreeNode<ElementoAcademico> hijo : nodo.getChildren()) {
            recolectar(hijo, resultado);
        }
    }

    private static List<Asignatura> asignaturasDe(List<ElementoAcademico> elementos) {
        List<Asignatura> asignaturas = new ArrayList<>();
        for (ElementoAcademico elemento : elementos) {
            if (elemento instanceof Asignatura asignatura) {
                asignaturas.add(asignatura);
            }
        }
        return asignaturas;
    }

    private static int entero(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El valor de " + campo + " debe ser un numero entero");
        }
    }
}
