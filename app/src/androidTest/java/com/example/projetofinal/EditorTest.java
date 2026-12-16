package com.example.projetofinal;

import android.content.Context;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.projetofinal.dao.ReviewDAO;
import com.example.projetofinal.modelo.Review;
import com.example.projetofinal.telas.EditorActivity;
import java.util.UUID;
import org.junit.Test;
import org.junit.runner.RunWith;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class EditorTest {
    private final Context contexto = InstrumentationRegistry.getInstrumentation().getTargetContext();

    @Test public void voltarRetornaAEstanteSemSalvar() {
        try (ReviewDAO dao = new ReviewDAO(contexto);
             ActivityScenario<MainActivity> tela = ActivityScenario.launch(MainActivity.class)) {
            int antes = dao.listar().size();
            onView(withId(R.id.nova)).perform(click());
            preencher(R.id.titulo, "Rascunho");
            preencher(R.id.nota, "8");
            preencher(R.id.texto, "Sem salvar");
            onView(withId(R.id.texto)).perform(click());
            onView(withId(R.id.voltar)).check(matches(isDisplayed())).perform(click());
            onView(withId(R.id.nova)).check(matches(isDisplayed()));
            assertEquals(antes, dao.listar().size());
        }
    }

    @Test public void mantemRascunhoAoRecriar() {
        try (ActivityScenario<EditorActivity> tela = ActivityScenario.launch(EditorActivity.class)) {
            preencher(R.id.titulo, "Lua");
            preencher(R.id.nota, "11");
            preencher(R.id.texto, "Rascunho");
            onView(withId(R.id.salvar)).perform(scrollTo(), click());
            tela.recreate();
            onView(withId(R.id.titulo)).check(matches(withText("Lua")));
            onView(withId(R.id.nota)).check(matches(withText("11")));
            onView(withId(R.id.texto)).check(matches(withText("Rascunho")));
        }
    }

    @Test public void cadastraEditaCancelaEConfirmaExclusao() {
        String titulo = "!Teste " + UUID.randomUUID();
        try (ReviewDAO dao = new ReviewDAO(contexto);
             ActivityScenario<MainActivity> tela = ActivityScenario.launch(MainActivity.class)) {
            try {
                onView(withId(R.id.nova)).perform(click());
                preencher(R.id.titulo, titulo);
                preencher(R.id.nota, "8");
                preencher(R.id.texto, "Arte");
                onView(withId(R.id.salvar)).perform(scrollTo(), click());
                onView(withText(titulo)).perform(click());
                long id = buscar(dao, titulo).id;
                preencher(R.id.nota, "10");
                onView(withId(R.id.salvar)).perform(scrollTo(), click());
                tela.recreate();
                onView(withText(titulo)).perform(click());
                assertEquals(10, dao.buscarPorId(id).nota);
                onView(withId(R.id.excluir)).perform(scrollTo(), click());
                onView(withText("Cancelar")).perform(click());
                assertNotNull(dao.buscarPorId(id));
                onView(withId(R.id.excluir)).perform(scrollTo(), click());
                onView(withText("Excluir")).perform(click());
                onView(withId(R.id.nova)).check(matches(isDisplayed()));
                assertNull(dao.buscarPorId(id));
            } finally {
                Review restante = buscar(dao, titulo);
                if (restante != null) dao.excluir(restante.id);
            }
        }
    }

    private Review buscar(ReviewDAO dao, String titulo) {
        for (Review r : dao.listar()) if (r.titulo.equals(titulo)) return r;
        return null;
    }

    private void preencher(int campo, String texto) {
        onView(withId(campo)).perform(scrollTo(), replaceText(texto), closeSoftKeyboard());
    }
}
