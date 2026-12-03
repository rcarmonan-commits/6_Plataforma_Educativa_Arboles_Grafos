package co.edu.unicartagena.plataforma.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Regresion: los nombres con tilde se leian mal cuando la entrada no venia de una consola. */
class ConsolaTest {

    private final String anterior = System.getProperty("stdin.encoding");

    @AfterEach
    void restaurar() {
        if (anterior == null) {
            System.clearProperty("stdin.encoding");
        } else {
            System.setProperty("stdin.encoding", anterior);
        }
    }

    @Test
    void leeTildesConLaCodificacionIndicada() {
        System.setProperty("stdin.encoding", "UTF-8");
        byte[] entrada = "Hidráulica\nÉtica Profesional\n".getBytes(StandardCharsets.UTF_8);
        Consola consola = new Consola(new ByteArrayInputStream(entrada), new PrintStream(new ByteArrayOutputStream()));
        assertEquals("Hidráulica", consola.leer("Nombre"));
        assertEquals("Ética Profesional", consola.leer("Nombre"));
    }
}
