package com.boss.analyticsacademy.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.CadastrarAnuncioActivity;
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

        if (!anuncio.isAtivo() || anuncio.getEstoque()==0) {

            holder.itemView.setAlpha(0.5f); // deixa o item "apagado"
            holder.txtInativo.setVisibility(View.VISIBLE);

        } else {

            holder.itemView.setAlpha(1f);
            holder.txtInativo.setVisibility(View.GONE);

        }
        holder.titulo.setText(anuncio.getTitulo());
        holder.valor.setText(anuncio.getValorString());
        holder.estoque.setText(String.valueOf(anuncio.getEstoque()));

        List<String> urlFotos = anuncio.getFotos();

        if (urlFotos != null && urlFotos.size() > 0) {
            Picasso.get()
                    .load(urlFotos.get(0))
                    .placeholder(R.drawable.stand_image)
                    .error(R.drawable.stand_image)
                    .into(holder.imgProduto2);
        } else {
            holder.imgProduto2.setImageResource(R.drawable.stand_image);
        }

        holder.itemView.setOnClickListener(view -> {

            Intent i = new Intent(context, CadastrarAnuncioActivity.class);
            i.putExtra("anuncioSelecionado", anuncio);
            context.startActivity(i);

        });

    }

    @Override
    public int getItemCount() {
        return anuncios != null ? anuncios.size() : 0;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView titulo, valor, estoque, txtInativo;
        private ImageView imgProduto2;


        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            titulo = itemView.findViewById(R.id.txt_titulo);
            valor = itemView.findViewById(R.id.txt_preco);
            imgProduto2 = itemView.findViewById(R.id.imgProduto2);
            estoque = itemView.findViewById(R.id.txtEstoque);
            txtInativo = itemView.findViewById(R.id.txtInativo);

        }
    }
}
