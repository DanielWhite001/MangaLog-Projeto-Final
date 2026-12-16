package com.example.projetofinal;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.projetofinal.dao.ReviewDAO;
import com.example.projetofinal.modelo.Review;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class ReviewDAOTest {
    private final Context contexto = InstrumentationRegistry.getInstrumentation().getTargetContext();

    @Test public void reabreOrdenaEAlteraSomenteOIdEscolhido() {
        long sol = 0, lua = 0, outra = 0;
        String titulo = "Lua d'água ? --";
        try {
            try (ReviewDAO dao = new ReviewDAO(contexto)) {
                sol = dao.cadastrar(new Review(0, "Sol", 8, "Arte"));
                lua = dao.cadastrar(new Review(0, titulo, 9, "Ritmo"));
                outra = dao.cadastrar(new Review(0, titulo, 7, "Final"));
            }
            try (ReviewDAO dao = new ReviewDAO(contexto)) {
                List<Review> lista = dao.listar();
                assertTrue(posicao(lista, outra) < posicao(lista, lua));
                assertTrue(posicao(lista, lua) < posicao(lista, sol));
                assertEquals(titulo, dao.buscarPorId(lua).titulo);
                dao.editar(new Review(lua, titulo, 10, "Releitura"));
                assertEquals(10, dao.buscarPorId(lua).nota);
                assertEquals("Releitura", dao.buscarPorId(lua).texto);
                assertEquals(7, dao.buscarPorId(outra).nota);
                dao.excluir(lua);
                assertNull(dao.buscarPorId(lua));
                assertNotNull(dao.buscarPorId(outra));
            }
        } finally {
            try (ReviewDAO dao = new ReviewDAO(contexto)) {
                for (long id : new long[]{sol, lua, outra}) {
                    if (id > 0 && dao.buscarPorId(id) != null) dao.excluir(id);
                }
            }
        }
    }

    private int posicao(List<Review> lista, long id) {
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).id == id) return i;
        }
        throw new AssertionError("ID ausente na lista: " + id);
    }
}
