package com.boss.analyticsacademy.adapter;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.VisualizacaoProdutosActivity;
import com.boss.analyticsacademy.model.AnuncioModel;
import com.bumptech.glide.Glide;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class AdapterProdutos extends RecyclerView.Adapter<AdapterProdutos.MyViewHolder> {

    private List<AnuncioModel> produtos;
    private Context context;

    public AdapterProdutos(List<AnuncioModel> produtoMOdel, Context context){
        this.produtos = produtoMOdel;
        this.context = context;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemLista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_produto,parent,false);

        return new MyViewHolder(itemLista);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        AnuncioModel anuncio = produtos.get(position);

        // ===== RESET OBRIGATÓRIO =====
        holder.nomeProduto.setText("");
        holder.precoProduto.setText("");
        holder.descontoProduto.setVisibility(View.GONE);
        holder.imagemProduto.setImageDrawable(null);

        // Nome
        if (anuncio.getNome() != null) {
            holder.nomeProduto.setText(anuncio.getNome());
        }

        // Preço
        if (anuncio.getValorString() != null) {
            holder.precoProduto.setText(anuncio.getValorString());
        }

        // Desconto
        if (anuncio.getDscontoPercentual() > 0) {
            holder.descontoProduto.setVisibility(View.VISIBLE);
            holder.descontoProduto.setText(anuncio.getDscontoPercentual() + "% OFF");
        }

        // Avaliaçãp
        holder.avaliacao.setText(Double.toString(anuncio.getAvaliacao()));
        if (anuncio.getAvaliacao() == 0) {
            holder.conLayAva.setVisibility(View.INVISIBLE);
        }

        // Imagem do produto (capa)
        List<String> urlFotos = anuncio.getFotos();

        if (urlFotos != null && !urlFotos.isEmpty()) {
            Picasso.get()
                    .load(urlFotos.get(0))
                    .placeholder(R.drawable.stand_image)
                    .error(R.drawable.stand_image)
                    .into(holder.imagemProduto);
        } else {
            holder.imagemProduto.setImageResource(R.drawable.stand_image);
        }

        holder.cardViewProduto.setOnClickListener(v -> {
            Intent intent = new Intent(context, VisualizacaoProdutosActivity.class);
            intent.putExtra("anuncio", anuncio);

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return produtos != null ? produtos.size() : 0;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView nomeProduto, precoProduto, descontoProduto, avaliacao;
        ImageView imagemProduto;
        CardView cardViewProduto;
        ConstraintLayout conLayAva;

        public MyViewHolder(View view) {
            super(view);
            nomeProduto = view.findViewById(R.id.text_nome);
            precoProduto = view.findViewById(R.id.text_preco);
            descontoProduto = view.findViewById(R.id.txtDesconto);
            avaliacao = view.findViewById(R.id.txtAvaAdaPro);
            conLayAva = view.findViewById(R.id.conLayAva);
            imagemProduto = view.findViewById(R.id.image_foto_produto);
            cardViewProduto = view.findViewById(R.id.cardViewProduto);


        }
    }
}