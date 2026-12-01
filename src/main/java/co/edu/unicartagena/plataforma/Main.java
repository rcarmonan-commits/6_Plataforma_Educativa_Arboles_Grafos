package co.edu.unicartagena.plataforma;

import co.edu.unicartagena.plataforma.data.DatosIniciales;
import co.edu.unicartagena.plataforma.ui.Consola;
import co.edu.unicartagena.plataforma.ui.MenuPlataforma;

/**
 * Punto de entrada: carga los datos de la facultad y abre el menu.
 * No contiene logica; solo conecta las piezas.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Consola consola = new Consola(System.in, System.out);
        new MenuPlataforma(DatosIniciales.crearPlataforma(), consola).iniciar();
    }
}
