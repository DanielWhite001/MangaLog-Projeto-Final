package com.example.projetofinal;

import com.example.projetofinal.modelo.DadosInvalidosException;
import com.example.projetofinal.modelo.Review;
import com.example.projetofinal.modelo.Validador;
import org.junit.Test;
import static org.junit.Assert.*;

public class ValidadorTest {
    @Test public void limpaCamposEPreservaId() throws DadosInvalidosException {
        Review r = Validador.validar(42, "  Lua ", " 10 ", " Arte bonita. ");
        assertEquals(42, r.id);
        assertEquals("Lua", r.titulo);
        assertEquals(10, r.nota);
        assertEquals("Arte bonita.", r.texto);
    }

    @Test public void aceitaLimites() throws DadosInvalidosException {
        Review r = Validador.validar(0, "A".repeat(100), "1", "B".repeat(2000));
        assertEquals(1, r.nota);
        assertEquals(100, r.titulo.length());
        assertEquals(2000, r.texto.length());
    }

    @Test public void rejeitaNotasInvalidas() {
        for (String nota : new String[]{null, "", "0", "11", "-1", "2.5", "dez"}) {
            assertThrows(DadosInvalidosException.class,
                    () -> Validador.validar(0, "Lua", nota, "Ótimo"));
        }
    }

    @Test public void rejeitaTituloInvalido() {
        for (String titulo : new String[]{null, "", " \u3000 ", "A".repeat(101)}) {
            assertThrows(DadosInvalidosException.class,
                    () -> Validador.validar(0, titulo, "8", "Ótimo"));
        }
    }

    @Test public void rejeitaTextoInvalido() {
        for (String texto : new String[]{null, "", "\t ", "B".repeat(2001)}) {
            assertThrows(DadosInvalidosException.class,
                    () -> Validador.validar(0, "Lua", "8", texto));
        }
    }
}
