package co.edu.unicartagena.plataforma.service;

import co.edu.unicartagena.plataforma.model.Asignatura;
import co.edu.unicartagena.plataforma.model.ElementoAcademico;
import co.edu.unicartagena.plataforma.model.Programa;
import co.edu.unicartagena.plataforma.model.Semestre;
import co.edu.unicartagena.plataforma.tree.TreeVisit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Dibuja el arbol y el grafo como imagenes SVG a partir de los datos en memoria.
 *
 * <p>La disposicion es deterministica, para que la imagen se pueda comparar con
 * lo que muestra la aplicacion:</p>
 * <ul>
 *   <li><b>Arbol:</b> una columna por nivel; los hijos conservan el orden de
 *       registro (el mismo del preorden) y cada padre queda centrado frente a sus
 *       hijos, asi que las conexiones nunca se cruzan.</li>
 *   <li><b>Grafo:</b> una banda por programa y una columna por semestre, tomados
 *       del arbol. Las flechas van de izquierda a derecha (del prerrequisito a la
 *       asignatura) y las que saltan semestres pasan por los espacios libres.</li>
 * </ul>
 */
public final class DibujoSvg {

    private static final String FUENTE = "Segoe UI, Arial, Helvetica, sans-serif";
    private static final double ANCHO_LETRA = 7.3;
    private static final int ALTO_CAJA = 40;
    private static final String[] COLOR_NIVEL = {"#1f4e79", "#2e75b6", "#9dc3e6", "#deebf7", "#f2f2f2"};
    private static final String[] TEXTO_NIVEL = {"#ffffff", "#ffffff", "#0b2540", "#0b2540", "#333333"};
    private static final String[][] COLOR_PROGRAMA = {
            {"#eef5fc", "#2e75b6"}, {"#eef8ee", "#3a8a3a"}, {"#fdf4e7", "#c07a12"}, {"#f4eefb", "#7a4fb0"}};

    private DibujoSvg() {
    }

    /* ================================================================== */
    /* Arbol                                                                */
    /* ================================================================== */

    public static String arbol(PlataformaEducativa p) {
        final int fila = 46;
        final int separacion = 56;
        final int margen = 20;

        List<TreeVisit<ElementoAcademico>> preorden = p.recorridoPreorden();
        Map<Integer, Integer> anchoNivel = new TreeMap<>();
        for (TreeVisit<ElementoAcademico> v : preorden) {
            anchoNivel.merge(v.level(), ancho(v.data()), Math::max);
        }
        Map<Integer, Integer> xNivel = new HashMap<>();
        int x = margen;
        for (Map.Entry<Integer, Integer> e : anchoNivel.entrySet()) {
            xNivel.put(e.getKey(), x);
            x += e.getValue() + separacion;
        }
        int anchoTotal = x - separacion + margen;

        // Las hojas ocupan filas consecutivas en preorden; un padre se centra entre su primer y ultimo hijo.
        Map<String, Double> y = new HashMap<>();
        int[] siguienteFila = {0};
        String raiz = preorden.get(0).data().getCodigo();
        ubicar(p, raiz, y, siguienteFila, fila, margen);
        int altoTotal = siguienteFila[0] * fila + 2 * margen;

        StringBuilder svg = inicio(anchoTotal, altoTotal);
        for (TreeVisit<ElementoAcademico> v : preorden) {
            ElementoAcademico e = v.data();
            int x0 = xNivel.get(v.level()) + ancho(e);
            double yc = y.get(e.getCodigo());
            for (ElementoAcademico hijo : p.hijos(e.getCodigo())) {
                int x1 = xNivel.get(v.level() + 1);
                double medio = x1 - separacion / 2.0;
                double yh = y.get(hijo.getCodigo());
                svg.append(String.format(Locale.ROOT,
                        "<path d=\"M%d %.1f H%.1f V%.1f H%d\" fill=\"none\" stroke=\"#5b6b7b\" stroke-width=\"1.4\" marker-end=\"url(#flecha)\"/>%n",
                        x0, yc, medio, yh, x1 - 2));
            }
        }
        for (TreeVisit<ElementoAcademico> v : preorden) {
            ElementoAcademico e = v.data();
            int nivel = Math.min(v.level(), COLOR_NIVEL.length - 1);
            caja(svg, xNivel.get(v.level()), y.get(e.getCodigo()) - ALTO_CAJA / 2.0, ancho(e), e,
                    COLOR_NIVEL[nivel], "#1f4e79", TEXTO_NIVEL[nivel], false);
        }
        return svg.append("</svg>\n").toString();
    }

    private static void ubicar(PlataformaEducativa p, String codigo, Map<String, Double> y,
                               int[] siguienteFila, int fila, int margen) {
        List<ElementoAcademico> hijos = p.hijos(codigo);
        if (hijos.isEmpty()) {
            y.put(codigo, margen + siguienteFila[0]++ * fila + fila / 2.0);
            return;
        }
        for (ElementoAcademico hijo : hijos) {
            ubicar(p, hijo.getCodigo(), y, siguienteFila, fila, margen);
        }
        double primero = y.get(hijos.get(0).getCodigo());
        double ultimo = y.get(hijos.get(hijos.size() - 1).getCodigo());
        y.put(codigo, (primero + ultimo) / 2);
    }

    /* ================================================================== */
    /* Grafo                                                                */
    /* ================================================================== */

    public static String grafo(PlataformaEducativa p) {
        final int margen = 20;
        final int separacionColumnas = 110;
        final int paso = 74;
        final int encabezado = 58;
        final int separacionBandas = 28;

        // 1. Agrupar las asignaturas por programa (banda) y semestre (columna), segun el arbol.
        Map<Programa, Map<Integer, List<Asignatura>>> bandas = new LinkedHashMap<>();
        Map<Integer, String> nombreSemestre = new TreeMap<>();
        for (Asignatura a : p.asignaturas()) {
            Programa programa = p.programaDe(a).orElseThrow();
            Semestre semestre = p.semestreDe(a).orElseThrow();
            nombreSemestre.putIfAbsent(semestre.getNumero(), semestre.getNombre());
            bandas.computeIfAbsent(programa, k -> new TreeMap<>())
                  .computeIfAbsent(semestre.getNumero(), k -> new ArrayList<>()).add(a);
        }

        // 2. Ordenar cada columna por el promedio de la fila de sus prerrequisitos (reduce cruces).
        Map<Asignatura, Integer> filaDe = new HashMap<>();
        for (Map<Integer, List<Asignatura>> columnas : bandas.values()) {
            for (List<Asignatura> columna : columnas.values()) {
                Map<Asignatura, Double> peso = new HashMap<>();
                for (int i = 0; i < columna.size(); i++) {
                    Asignatura a = columna.get(i);
                    double suma = 0;
                    int cuenta = 0;
                    for (Asignatura pre : p.prerrequisitosDirectos(a.getCodigo())) {
                        if (filaDe.containsKey(pre)) {
                            suma += filaDe.get(pre);
                            cuenta++;
                        }
                    }
                    peso.put(a, cuenta == 0 ? i : suma / cuenta + i * 0.001);
                }
                columna.sort(Comparator.comparingDouble(peso::get));
                for (int i = 0; i < columna.size(); i++) {
                    filaDe.put(columna.get(i), i);
                }
            }
        }

        // 3. Posiciones: ancho de cada columna y alto de cada banda.
        Map<Integer, Integer> anchoColumna = new TreeMap<>();
        for (Map<Integer, List<Asignatura>> columnas : bandas.values()) {
            columnas.forEach((sem, lista) -> lista.forEach(a -> anchoColumna.merge(sem, ancho(a), Math::max)));
        }
        Map<Integer, Integer> xColumna = new HashMap<>();
        int x = margen + 14;
        for (Map.Entry<Integer, Integer> e : anchoColumna.entrySet()) {
            xColumna.put(e.getKey(), x);
            x += e.getValue() + separacionColumnas;
        }
        int anchoTotal = x - separacionColumnas + margen + 14;

        Map<Asignatura, double[]> posicion = new HashMap<>();
        Map<Programa, int[]> limitesBanda = new LinkedHashMap<>();
        Map<String, Integer> filasEnCelda = new HashMap<>();
        int yBanda = margen;
        for (Map.Entry<Programa, Map<Integer, List<Asignatura>>> banda : bandas.entrySet()) {
            int filas = banda.getValue().values().stream().mapToInt(List::size).max().orElse(1);
            int alto = encabezado + filas * paso;
            limitesBanda.put(banda.getKey(), new int[]{yBanda, alto});
            for (Map.Entry<Integer, List<Asignatura>> col : banda.getValue().entrySet()) {
                filasEnCelda.put(banda.getKey().getCodigo() + col.getKey(), col.getValue().size());
                for (int i = 0; i < col.getValue().size(); i++) {
                    Asignatura a = col.getValue().get(i);
                    posicion.put(a, new double[]{xColumna.get(col.getKey()),
                            yBanda + encabezado + i * paso + (paso - ALTO_CAJA) / 2.0, col.getKey()});
                }
            }
            yBanda += alto + separacionBandas;
        }
        int altoTotal = yBanda - separacionBandas + margen;

        StringBuilder svg = inicio(anchoTotal, altoTotal);

        // 4. Fondos: una banda por programa y un recuadro por semestre.
        int indice = 0;
        for (Map.Entry<Programa, int[]> banda : limitesBanda.entrySet()) {
            String[] color = COLOR_PROGRAMA[indice++ % COLOR_PROGRAMA.length];
            int y0 = banda.getValue()[0];
            int alto = banda.getValue()[1];
            svg.append(String.format(Locale.ROOT,
                    "<rect x=\"%d\" y=\"%d\" width=\"%d\" height=\"%d\" rx=\"10\" fill=\"%s\" stroke=\"%s\" stroke-width=\"1.5\"/>%n",
                    margen, y0, anchoTotal - 2 * margen, alto, color[0], color[1]));
            svg.append(String.format(Locale.ROOT,
                    "<text x=\"%d\" y=\"%d\" font-size=\"14\" font-weight=\"bold\" fill=\"%s\">%s (%s)</text>%n",
                    margen + 12, y0 + 22, color[1], xml(banda.getKey().getNombre()), xml(banda.getKey().getCodigo())));
            for (Integer sem : bandas.get(banda.getKey()).keySet()) {
                svg.append(String.format(Locale.ROOT,
                        "<text x=\"%.1f\" y=\"%d\" font-size=\"12\" fill=\"#444\" text-anchor=\"middle\">%s</text>%n",
                        xColumna.get(sem) + anchoColumna.get(sem) / 2.0, y0 + 46, xml(nombreSemestre.get(sem))));
            }
        }

        // 5. Puertos: si a una caja llegan (o salen) varias flechas, se reparten a lo alto
        //    de la caja en el orden vertical del otro extremo, para que no se confundan.
        Map<Asignatura, List<Asignatura>> salidas = new HashMap<>();
        Map<Asignatura, List<Asignatura>> entradas = new HashMap<>();
        p.listaAdyacencia().forEach((origen, destinos) -> {
            for (Asignatura destino : destinos) {
                salidas.computeIfAbsent(origen, k -> new ArrayList<>()).add(destino);
                entradas.computeIfAbsent(destino, k -> new ArrayList<>()).add(origen);
            }
        });
        Comparator<Asignatura> porAltura = Comparator.comparingDouble(a -> posicion.get(a)[1]);
        salidas.values().forEach(l -> l.sort(porAltura));
        entradas.values().forEach(l -> l.sort(porAltura));

        // 6. Aristas. Las que saltan semestres cruzan cada columna intermedia por un espacio libre.
        Map<String, Integer> usoHueco = new HashMap<>();
        for (Map.Entry<Asignatura, List<Asignatura>> e : p.listaAdyacencia().entrySet()) {
            Asignatura origen = e.getKey();
            double[] po = posicion.get(origen);
            Programa programa = p.programaDe(origen).orElseThrow();
            for (Asignatura destino : e.getValue()) {
                double[] pd = posicion.get(destino);
                List<Asignatura> deOrigen = salidas.get(origen);
                List<Asignatura> aDestino = entradas.get(destino);
                double ySale = po[1] + (deOrigen.indexOf(destino) + 1.0) * ALTO_CAJA / (deOrigen.size() + 1);
                double yLlega = pd[1] + (aDestino.indexOf(origen) + 1.0) * ALTO_CAJA / (aDestino.size() + 1);
                List<double[]> puntos = new ArrayList<>();
                puntos.add(new double[]{po[0] + ancho(origen), ySale});
                int desde = (int) po[2];
                int hasta = (int) pd[2];
                for (int c = desde + 1; c < hasta; c++) {
                    if (!xColumna.containsKey(c)) {
                        continue;
                    }
                    double t = (double) (c - desde) / (hasta - desde);
                    double yIdeal = ySale + t * (yLlega - ySale);
                    int[] banda = limitesBanda.get(programa);
                    double yHueco = hueco(banda[0] + encabezado, paso,
                            filasEnCelda.getOrDefault(programa.getCodigo() + c, 0),
                            (banda[1] - encabezado) / paso, yIdeal);
                    String clave = c + ":" + Math.round(yHueco);
                    int uso = usoHueco.merge(clave, 1, Integer::sum) - 1;
                    yHueco += (uso % 2 == 0 ? 1 : -1) * ((uso + 1) / 2) * 7;
                    puntos.add(new double[]{xColumna.get(c) - 18, yHueco});
                    puntos.add(new double[]{xColumna.get(c) + anchoColumna.get(c) + 18, yHueco});
                }
                puntos.add(new double[]{pd[0] - 2, yLlega});
                svg.append("<path d=\"").append(trazo(puntos))
                   .append("\" fill=\"none\" stroke=\"#3d4a57\" stroke-width=\"1.5\" marker-end=\"url(#flecha)\"/>\n");
            }
        }

        // 7. Cajas encima de las aristas. Las asignaturas sin conexiones van con borde punteado.
        for (Map.Entry<Asignatura, double[]> e : posicion.entrySet()) {
            Asignatura a = e.getKey();
            boolean aislada = p.gradoEntrada(a.getCodigo()) + p.gradoSalida(a.getCodigo()) == 0;
            caja(svg, e.getValue()[0], e.getValue()[1], ancho(a), a, "#ffffff", "#1f4e79", "#0b2540", aislada);
        }
        return svg.append("</svg>\n").toString();
    }

    /**
     * Altura libre de una columna mas cercana a {@code yIdeal}: el espacio entre dos
     * cajas, el borde superior o inferior de la banda, o una fila vacia.
     */
    private static double hueco(int yPrimeraFila, int paso, int filasCelda, int filasBanda, double yIdeal) {
        List<Double> candidatos = new ArrayList<>();
        candidatos.add(yPrimeraFila + 6.0);
        for (int i = 1; i < filasBanda; i++) {
            candidatos.add((double) yPrimeraFila + i * paso);
        }
        candidatos.add(yPrimeraFila + filasBanda * paso - 8.0);
        for (int i = filasCelda; i < filasBanda; i++) {
            candidatos.add(yPrimeraFila + i * paso + paso / 2.0);
        }
        double mejor = candidatos.get(0);
        for (double c : candidatos) {
            if (Math.abs(c - yIdeal) < Math.abs(mejor - yIdeal)) {
                mejor = c;
            }
        }
        return mejor;
    }

    /** Une los puntos con curvas suaves entre columnas y rectas dentro de los huecos. */
    private static String trazo(List<double[]> puntos) {
        StringBuilder d = new StringBuilder(String.format(Locale.ROOT, "M%.1f %.1f", puntos.get(0)[0], puntos.get(0)[1]));
        for (int i = 1; i < puntos.size(); i++) {
            double[] a = puntos.get(i - 1);
            double[] b = puntos.get(i);
            boolean dentroDeHueco = i % 2 == 0 && i < puntos.size() - 1;
            if (dentroDeHueco) {
                d.append(String.format(Locale.ROOT, " L%.1f %.1f", b[0], b[1]));
            } else {
                double medio = (a[0] + b[0]) / 2;
                d.append(String.format(Locale.ROOT, " C%.1f %.1f %.1f %.1f %.1f %.1f", medio, a[1], medio, b[1], b[0], b[1]));
            }
        }
        return d.toString();
    }

    /* ================================================================== */
    /* Apoyo                                                                */
    /* ================================================================== */

    private static StringBuilder inicio(int ancho, int alto) {
        StringBuilder svg = new StringBuilder();
        svg.append(String.format(Locale.ROOT,
                "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%d\" height=\"%d\" viewBox=\"0 0 %d %d\" font-family=\"%s\">%n",
                ancho, alto, ancho, alto, FUENTE));
        svg.append("<defs><marker id=\"flecha\" viewBox=\"0 0 10 10\" refX=\"9\" refY=\"5\" markerWidth=\"7\" "
                + "markerHeight=\"7\" orient=\"auto-start-reverse\"><path d=\"M0 0 L10 5 L0 10 z\" fill=\"#3d4a57\"/>"
                + "</marker></defs>\n");
        svg.append(String.format(Locale.ROOT, "<rect width=\"%d\" height=\"%d\" fill=\"#ffffff\"/>%n", ancho, alto));
        return svg;
    }

    private static void caja(StringBuilder svg, double x, double y, int ancho, ElementoAcademico e,
                             String fondo, String borde, String texto, boolean punteado) {
        svg.append(String.format(Locale.ROOT,
                "<rect x=\"%.1f\" y=\"%.1f\" width=\"%d\" height=\"%d\" rx=\"6\" fill=\"%s\" stroke=\"%s\" stroke-width=\"1.3\"%s/>%n",
                x, y, ancho, ALTO_CAJA, fondo, borde, punteado ? " stroke-dasharray=\"5 4\"" : ""));
        svg.append(String.format(Locale.ROOT,
                "<text x=\"%.1f\" y=\"%.1f\" font-size=\"12.5\" font-weight=\"bold\" fill=\"%s\" text-anchor=\"middle\">%s</text>%n",
                x + ancho / 2.0, y + 16, texto, xml(e.getCodigo())));
        svg.append(String.format(Locale.ROOT,
                "<text x=\"%.1f\" y=\"%.1f\" font-size=\"12\" fill=\"%s\" text-anchor=\"middle\">%s</text>%n",
                x + ancho / 2.0, y + 32, texto, xml(e.getNombre())));
    }

    private static int ancho(ElementoAcademico e) {
        int letras = Math.max(e.getCodigo().length(), e.getNombre().length());
        return (int) Math.ceil(letras * ANCHO_LETRA) + 22;
    }

    private static String xml(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
