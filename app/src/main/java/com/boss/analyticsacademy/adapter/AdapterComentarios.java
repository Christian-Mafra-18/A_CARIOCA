package com.boss.analyticsacademy.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.RatingBar;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.ComentariosModel;

import java.util.List;

public class AdapterComentarios extends RecyclerView.Adapter<AdapterComentarios.ComentarioViewHolder> {

    private Context context;
    private List<ComentariosModel> comentariosList;

    public AdapterComentarios(Context context, List<ComentariosModel> comentarios){
        this.context = context;
        this.comentariosList = comentarios;
    }

    @NonNull
    @Override
    public ComentarioViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.adapter_comentario, parent, false);



        return new ComentarioViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ComentarioViewHolder holder, int position) {
        ComentariosModel comentario = comentariosList.get(position);

        // Nome
        holder.nome.setText(comentario.getAutorNome());

        // Comentário
        holder.comentario.setText(comentario.getComentario());
        //holder.comentario.setMaxLines(3);

        // Avaliação
        holder.ratingBar.setRating(comentario.getAvaliacao());
        holder.nota.setText(String.valueOf(comentario.getAvaliacao()));

        // 🔥 FUTURO: carregar imagem do usuário
        // Glide.with(context).load(comentario.getAutorFoto()).into(holder.foto);

        // 🔥 FUTURO: mídias (RecyclerView interno)
        if (comentario.getMidias() != null && !comentario.getMidias().isEmpty()) {
            holder.recyclerMidias.setVisibility(View.VISIBLE);

            // Aqui você cria um adapter horizontal depois
            // AdapterMidias adapterMidias = new AdapterMidias(context, comentario.getMidias());
            // holder.recyclerMidias.setAdapter(adapterMidias);

        } else {
            holder.recyclerMidias.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return comentariosList != null ? comentariosList.size() : 0;
    }

    public static class ComentarioViewHolder extends RecyclerView.ViewHolder {

        TextView nome, comentario, nota;
        RatingBar ratingBar;
        ImageView foto;
        RecyclerView recyclerMidias;

        public ComentarioViewHolder(@NonNull View itemView) {
            super(itemView);

            nome = itemView.findViewById(R.id.textView110);
            comentario = itemView.findViewById(R.id.textView116);
            nota = itemView.findViewById(R.id.textView111);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            foto = itemView.findViewById(R.id.imageView15);
            recyclerMidias = itemView.findViewById(R.id.recyclerViewMidiasComentarios);
        }
    }
}