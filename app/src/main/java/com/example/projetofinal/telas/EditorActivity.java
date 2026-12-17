package com.example.projetofinal.telas;

import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.projetofinal.R;
import com.example.projetofinal.dao.ReviewDAO;
import com.example.projetofinal.modelo.Review;
import com.example.projetofinal.modelo.Validador;
import com.example.projetofinal.modelo.DadosInvalidosException;

public class EditorActivity extends AppCompatActivity {

    public static final String ID = "review_id";

    private EditText titulo;
    private EditText nota;
    private EditText texto;

    private long id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_editor);

        // Evita sobreposição com as barras do Android
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.editor), (v, insets) -> {

                    Insets barras = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                                    | WindowInsetsCompat.Type.ime());

                    v.setPadding(barras.left, barras.top,
                            barras.right, barras.bottom);

                    return insets;
                });

        // Conecta os campos do XML ao Java
        titulo = findViewById(R.id.titulo);
        nota = findViewById(R.id.nota);
        texto = findViewById(R.id.texto);

        // Recebe o ID enviado pela tela principal
        id = getIntent().getLongExtra(ID, 0);

        // Botão voltar
        findViewById(R.id.voltar).setOnClickListener(
                v -> finish()
        );

        // Botão salvar
        findViewById(R.id.salvar).setOnClickListener(
                v -> salvar()
        );

        // Verifica se estamos editando uma review
        if (id != 0) {

            TextView cabecalho = findViewById(R.id.cabecalho);
            cabecalho.setText("Editar Review");

            View excluir = findViewById(R.id.excluir);
            excluir.setVisibility(View.VISIBLE);

            excluir.setOnClickListener(
                    v -> confirmarExclusao()
            );

            // Evita perder alterações ao girar a tela
            if (savedInstanceState == null) {
                carregar();
            }
        }
    }

    // Busca a review existente no banco
    private void carregar() {

        try (ReviewDAO dao = new ReviewDAO(this)) {

            Review review = dao.buscarPorId(id);

            if (review == null) {
                mensagem("Review não encontrada.");
                finish();
                return;
            }

            titulo.setText(review.titulo);
            nota.setText(String.valueOf(review.nota));
            texto.setText(review.texto);

        } catch (SQLiteException erro) {
            ErroBanco.informar(this, "Erro ao carregar a review.", erro);
            finish();
        }
    }

    // Valida e salva os dados
    private void salvar() {

        try (ReviewDAO dao = new ReviewDAO(this)) {

            Review review = Validador.validar(
                    id,
                    titulo.getText().toString(),
                    nota.getText().toString(),
                    texto.getText().toString()
            );

            if (id == 0) {

                dao.cadastrar(review);
                mensagem("Review cadastrada com sucesso!");

            } else {

                dao.editar(review);
                mensagem("Review atualizada com sucesso!");
            }

            finish();

        } catch (DadosInvalidosException erro) {

            mensagem(erro.getMessage());

        } catch (SQLiteException erro) {

            ErroBanco.informar(this, "Erro ao salvar a review.", erro);
        }
    }

    // Solicita confirmação antes de excluir
    private void confirmarExclusao() {

        new AlertDialog.Builder(this)
                .setTitle("Excluir Review?")
                .setMessage("Essa ação não poderá ser desfeita.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir",
                        (dialog, opcao) -> excluir())
                .show();
    }

    // Exclui a review do banco
    private void excluir() {

        try (ReviewDAO dao = new ReviewDAO(this)) {

            dao.excluir(id);

            mensagem("Review excluída com sucesso!");

            finish();

        } catch (SQLiteException erro) {

            ErroBanco.informar(this, "Erro ao excluir a review.", erro);
        }
    }

    // Exibe mensagens temporárias na tela
    private void mensagem(String mensagem) {

        Toast.makeText(this, mensagem,
                Toast.LENGTH_LONG).show();
    }
}