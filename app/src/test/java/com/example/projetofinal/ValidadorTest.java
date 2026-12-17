package com.example.projetofinal;

import com.example.projetofinal.modelo.DadosInvalidosException;
import com.example.projetofinal.modelo.Review;
import com.example.projetofinal.modelo.Validador;
import org.junit.Test;
import static org.junit.Assert.*;

public class ValidadorTest {
    // RF06
    @Test public void contaPontosDeCodigoNosLimites() throws DadosInvalidosException {
        String titulo = "A".repeat(99) + "📚";
        String texto = "B".repeat(1999) + "📚";
        Review r = Validador.validar(0, titulo, "8", texto);
        assertEquals(titulo, r.titulo);
        assertEquals(texto, r.texto);
        assertThrows(DadosInvalidosException.class,
                () -> Validador.validar(0, titulo + "A", "8", texto));
        assertThrows(DadosInvalidosException.class,
                () -> Validador.validar(0, titulo, "8", texto + "B"));
    }


    // RF01, RF04
    @Test public void limpaCamposEPreservaId() throws DadosInvalidosException {
        Review r = Validador.validar(42, "  Lua ", " 10 ", " Arte bonita. ");
        assertEquals(42, r.id);
        assertEquals("Lua", r.titulo);
        assertEquals(10, r.nota);
        assertEquals("Arte bonita.", r.texto);
    }

    // RF06
    @Test public void aceitaLimites() throws DadosInvalidosException {
        Review r = Validador.validar(0, "A".repeat(100), "1", "B".repeat(2000));
        assertEquals(1, r.nota);
        assertEquals(100, r.titulo.length());
        assertEquals(2000, r.texto.length());
    }

    // RF06
    @Test public void rejeitaNotasInvalidas() {
        for (String nota : new String[]{null, "", "0", "11", "-1", "2.5", "dez"}) {
            assertThrows(DadosInvalidosException.class,
                    () -> Validador.validar(0, "Lua", nota, "Ótimo"));
        }
    }

    // RF06
    @Test public void rejeitaTituloInvalido() {
        for (String titulo : new String[]{null, "", " \u3000 ", "A".repeat(101)}) {
            assertThrows(DadosInvalidosException.class,
                    () -> Validador.validar(0, titulo, "8", "Ótimo"));
        }
    }

    // RF06
    @Test public void rejeitaTextoInvalido() {
        for (String texto : new String[]{null, "", "\t ", "B".repeat(2001)}) {
            assertThrows(DadosInvalidosException.class,
                    () -> Validador.validar(0, "Lua", "8", texto));
        }
    }
}
