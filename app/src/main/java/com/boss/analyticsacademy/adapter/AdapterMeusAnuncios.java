package com.boss.analyticsacademy.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.AnuncioModel;
import com.squareup.picasso.Picasso;

import java.util.List;

public class AdapterMeusAnuncios extends RecyclerView.Adapter<AdapterMeusAnuncios.MyViewHolder> {

    List<AnuncioModel> anuncios;
    private Context context;

    public AdapterMeusAnuncios(List<AnuncioModel> anuncios, Context context) {
        this.anuncios = anuncios;
        this.context = context;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View item = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_meus_anuncios, parent, false);

        return new MyViewHolder(item);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        AnuncioModel anuncio = anuncios.get(position);
        holder.titulo.setText((anuncio.getTitulo()));
        holder.valor.setText((anuncio.getValorString()));
        holder.estoque.setText(String.valueOf(anuncio.getEstoque()));

        List<String> urlFotos = anuncio.getFotos();
        String urlCapa = urlFotos.get(0);

        Picasso.get().load(urlCapa).into(holder.imgProduto2);
    }

    @Override
    public int getItemCount() {
        return anuncios.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView titulo, valor, estoque;
        private ImageView imgProduto2;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            titulo = itemView.findViewById(R.id.txt_titulo);
            valor = itemView.findViewById(R.id.txt_preco);
            imgProduto2 = itemView.findViewById(R.id.imgProduto2);
            estoque = itemView.findViewById(R.id.txtEstoque);
        }
    }
}
