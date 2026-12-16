package com.example.projetofinal.telas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetofinal.R;
import com.example.projetofinal.modelo.Review;

import java.util.List;
import java.util.function.LongConsumer;

public class ReviewAdapter extends
        RecyclerView.Adapter<ReviewAdapter.Cartao> {

    private final List<Review> lista;
    private final LongConsumer abrir;

    // Recebe as reviews e o toque
    public ReviewAdapter(List<Review> lista, LongConsumer abrir) {
        this.lista = lista;
        this.abrir = abrir;
    }

    // Cria o cartão utilizando o arquivo XML
    @NonNull
    @Override
    public Cartao onCreateViewHolder(
            @NonNull ViewGroup pai, int tipo) {

        View view = LayoutInflater.from(pai.getContext())
                .inflate(R.layout.item_review, pai, false);

        return new Cartao(view);
    }

    // Preenche cada cartão com os dados da review
    @Override
    public void onBindViewHolder(
            @NonNull Cartao cartao, int posicao) {

        Review review = lista.get(posicao);

        cartao.nome.setText(review.titulo);
        cartao.pontos.setText("★ " + review.nota + "/10");
        cartao.resumo.setText(review.texto);

        // Envia o ID da review selecionada
        cartao.itemView.setOnClickListener(
                v -> abrir.accept(review.id)
        );
    }

    // Retorna a quantidade de resenhas
    @Override
    public int getItemCount() {
        return lista.size();
    }

    // Guarda as referências dos componentes do cartão
    static class Cartao extends RecyclerView.ViewHolder {

        TextView nome;
        TextView pontos;
        TextView resumo;

        public Cartao(@NonNull View itemView) {
            super(itemView);

            nome = itemView.findViewById(R.id.nome);
            pontos = itemView.findViewById(R.id.pontos);
            resumo = itemView.findViewById(R.id.resumo);
        }
    }
}