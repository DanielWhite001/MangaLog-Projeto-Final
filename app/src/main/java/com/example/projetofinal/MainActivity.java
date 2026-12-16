package com.example.projetofinal;

import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetofinal.dao.ReviewDAO;
import com.example.projetofinal.modelo.Review;
import com.example.projetofinal.telas.EditorActivity;
import com.example.projetofinal.telas.ReviewAdapter;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView lista;
    private TextView total;
    private TextView vazio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_main);

        // Evita sobreposição com as barras do Android
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets barras = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(barras.left, barras.top,
                            barras.right, barras.bottom);

                    return insets;
                });

        // Conecta os componentes do XML ao Java
        lista = findViewById(R.id.lista);
        total = findViewById(R.id.total);
        vazio = findViewById(R.id.vazio);

        // Organiza os cartões em uma lista vertical
        lista.setLayoutManager(
                new LinearLayoutManager(this)
        );

        // Abre o formulário para uma nova review
        findViewById(R.id.nova).setOnClickListener(
                v -> abrir(0)
        );
    }

    // Abre a tela de cadastro ou edição
    private void abrir(long id) {

        Intent intent = new Intent(
                MainActivity.this,
                EditorActivity.class
        );

        intent.putExtra(EditorActivity.ID, id);

        startActivity(intent);
    }

    // Atualiza a lista ao entrar ou retornar à tela
    @Override
    protected void onResume() {
        super.onResume();

        carregarReviews();
    }

    // Consulta o banco e exibe as reviews
    private void carregarReviews() {

        try (ReviewDAO dao = new ReviewDAO(this)) {

            List<Review> reviews = dao.listar();

            ReviewAdapter adapter = new ReviewAdapter(
                    reviews, this::abrir
            );

            lista.setAdapter(adapter);

            // Atualiza o contador de reviews
            int quantidade = reviews.size();

            if (quantidade == 0) {

                total.setText("Nenhuma Review");

            } else if (quantidade == 1) {

                total.setText("1 Review");

            } else {

                total.setText(quantidade + " Reviews");
            }

            // Verifica se existem reviews cadastradas
            if (reviews.isEmpty()) {

                vazio.setVisibility(View.VISIBLE);
                lista.setVisibility(View.GONE);

            } else {

                vazio.setVisibility(View.GONE);
                lista.setVisibility(View.VISIBLE);
            }

        } catch (SQLiteException erro) {

            Toast.makeText(
                    this,
                    "Erro ao carregar as reviews.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}