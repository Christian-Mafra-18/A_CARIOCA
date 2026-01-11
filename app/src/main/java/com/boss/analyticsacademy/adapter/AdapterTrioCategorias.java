package com.boss.analyticsacademy.adapter;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.GruposCations;
import com.boss.analyticsacademy.model.Trio_catalogo_model;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdapterTrioCategorias extends RecyclerView.Adapter<AdapterTrioCategorias.MyViewHolder> {
    private List<Trio_catalogo_model> trioCategoriasList;


    public AdapterTrioCategorias(List<Trio_catalogo_model> trioCategoriasLists) {
        this.trioCategoriasList = trioCategoriasLists;
    }


    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemLista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_trio_categorias,parent,false);

        return new MyViewHolder(itemLista);

    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Trio_catalogo_model trio_catalogo_model = trioCategoriasList.get(position);
        holder.tituloTrio.setText(trio_catalogo_model.getTitulo());

        holder.imagemProduto1.setImageResource(trio_catalogo_model.getImagemProduto1());


        holder.nomeProduto1.setText(trio_catalogo_model.getNomeProduto1());
        holder.precoProduto1.setText(trio_catalogo_model.getPrecoProduto1());
        holder.imagemProduto1.setImageResource(trio_catalogo_model.getImagemProduto1());

        holder.nomeProduto2.setText(trio_catalogo_model.getNomeProduto2());
        holder.precoProduto2.setText(trio_catalogo_model.getPrecoProduto2());
        holder.imagemProduto2.setImageResource(trio_catalogo_model.getImagemProduto2());

        holder.nomeProduto3.setText(trio_catalogo_model.getNomeProduto3());
        holder.precoProduto3.setText(trio_catalogo_model.getPrecoProduto3());
        holder.imagemProduto3.setImageResource(trio_catalogo_model.getImagemProduto3());
    }

    @Override
    public int getItemCount() {
        return trioCategoriasList != null ? trioCategoriasList.size() : 0;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView nomeProduto1, nomeProduto2, nomeProduto3, precoProduto1, precoProduto2, precoProduto3, tituloTrio;
        ImageView imagemProduto1, imagemProduto2, imagemProduto3;


        public MyViewHolder(View view) {
            super(view);

            tituloTrio = view.findViewById(R.id.titulo_trio);

            nomeProduto1 = view.findViewById(R.id.nomeProduto1);
            precoProduto1 = view.findViewById(R.id.precoProduto1);
            imagemProduto1 = view.findViewById(R.id.imagemProduto1);

            nomeProduto2 = view.findViewById(R.id.nomeProduto2);
            precoProduto2 = view.findViewById(R.id.precoProduto2);
            imagemProduto2 = view.findViewById(R.id.imagemProduto2);

            nomeProduto3 = view.findViewById(R.id.nomeProduto3);
            precoProduto3 = view.findViewById(R.id.precoProduto3);
            imagemProduto3 = view.findViewById(R.id.imagemProduto3);

        }
    }


}
