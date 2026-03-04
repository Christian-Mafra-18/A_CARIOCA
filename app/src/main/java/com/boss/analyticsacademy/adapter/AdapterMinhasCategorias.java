package com.boss.analyticsacademy.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.CategoriaModel;
import com.squareup.picasso.Picasso;

import java.util.List;

public class AdapterMinhasCategorias extends RecyclerView.Adapter<AdapterMinhasCategorias.MyViewHolder> {

    List<CategoriaModel> categorias;
    private Context context;

    public AdapterMinhasCategorias(List<CategoriaModel> categorias, Context context) {
        this.categorias = categorias;
        this.context = context;
    }

    @NonNull
    @Override
    public AdapterMinhasCategorias.MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View item = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_minhas_categorias, parent, false);

        return new AdapterMinhasCategorias.MyViewHolder(item);
    }

    @Override
    public void onBindViewHolder(@NonNull AdapterMinhasCategorias.MyViewHolder holder, int position) {
        CategoriaModel categoria = categorias.get(position);
        holder.titulo.setText((categoria.getTitulo()));

        List<String> urlFotos = categoria.getFotos();

        if (urlFotos != null && !urlFotos.isEmpty()) {
            Picasso.get().load(urlFotos.get(0)).into(holder.imgCategoriaAdapter);
        }


    }

    @Override
    public int getItemCount() {
        return categorias.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView titulo, valor, estoque;
        private ImageView imgCategoriaAdapter;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            titulo = itemView.findViewById(R.id.txtTituloCategoria);
            imgCategoriaAdapter = itemView.findViewById(R.id.imgCategoriaAdapter);
        }
    }
}
