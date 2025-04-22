package com.boss.analyticsacademy.adapter;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.boss.analyticsacademy.R;

public class AdapterProdutos extends RecyclerView.Adapter<AdapterProdutos.MyViewHolder> {

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemLista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_produto,parent,false);

        return new MyViewHolder(itemLista);

    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.nomeProduto.setText("Erlenmeyer Flask");
        holder.precoProduto.setText("R$100,00");
        holder.imagemProduto.setImageResource(R.drawable.image3);

    }

    @Override
    public int getItemCount() {
        return 15;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        TextView nomeProduto;
        TextView precoProduto;
        ImageView imagemProduto;

        public MyViewHolder(View view) {
            super(view);
            nomeProduto = view.findViewById(R.id.text_nome);
            precoProduto = view.findViewById(R.id.text_preco);
            imagemProduto = view.findViewById(R.id.image_foto_produto);
        }
    }


}
