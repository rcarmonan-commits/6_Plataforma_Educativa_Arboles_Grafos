package co.edu.unicartagena.plataforma.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Entrada y salida por consola. Aisla al menu de {@link Scanner} y de
 * {@link System#out} para que la lectura de datos no se mezcle con la logica.
 */
public class Consola {

    private final Scanner entrada;
    private final PrintStream salida;

    public Consola(InputStream in, PrintStream out) {
        this.entrada = new Scanner(in, charsetDeEntrada());
        this.salida = out;
    }

    /**
     * Se lee con la misma codificacion con la que se escribe. En Windows la consola
     * puede no ser UTF-8, y desde JDK 22 {@code System.console()} existe aunque la
     * entrada llegue por tuberia o desde el IDE, con una codificacion que no
     * corresponde a lo que se escribe: por eso no se usa. Orden: stdin.encoding,
     * stdout.encoding (que la JVM ajusta a la consola y los scripts fijan en UTF-8)
     * y, al final, la codificacion por defecto.
     */
    static Charset charsetDeEntrada() {
        for (String propiedad : new String[]{"stdin.encoding", "stdout.encoding", "sun.stdout.encoding"}) {
            String valor = System.getProperty(propiedad);
            if (valor != null && Charset.isSupported(valor)) {
                return Charset.forName(valor);
            }
        }
        return Charset.defaultCharset();
    }

    public void escribir(String texto) {
        salida.println(texto);
    }

    public void escribir() {
        salida.println();
    }

    public void titulo(String texto) {
        salida.println();
        salida.println("── " + texto + " " + "─".repeat(Math.max(3, 66 - texto.length())));
    }

    public void exito(String texto) {
        salida.println("  [OK] " + texto);
    }

    public void error(String texto) {
        salida.println("  [X] " + texto);
    }

    public void nota(String texto) {
        salida.println("  [i] " + texto);
    }

    /** Lee una linea; devuelve cadena vacia si se acaba la entrada. */
    public String leer(String pregunta) {
        salida.print("  " + pregunta + ": ");
        salida.flush();
        try {
            return entrada.nextLine().trim();
        } catch (NoSuchElementException e) {
            throw new EntradaTerminadaException();
        }
    }

    /** Lee un texto que no puede quedar vacio. */
    public String leerObligatorio(String pregunta) {
        while (true) {
            String texto = leer(pregunta);
            if (!texto.isEmpty()) {
                return texto;
            }
            error("Este dato es obligatorio.");
        }
    }

    public int leerEntero(String pregunta) {
        while (true) {
            String texto = leer(pregunta);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                error("Escribe un numero entero.");
            }
        }
    }

    public boolean confirmar(String pregunta) {
        String respuesta = leer(pregunta + " (s/n)").toLowerCase();
        return respuesta.startsWith("s");
    }

    public void pausa() {
        leer("Enter para volver al menu");
    }

    /** Se lanza cuando ya no hay mas entrada (por ejemplo, al redirigir un archivo). */
    public static class EntradaTerminadaException extends RuntimeException {
        public EntradaTerminadaException() {
            super("No hay mas entrada");
        }
    }
}
