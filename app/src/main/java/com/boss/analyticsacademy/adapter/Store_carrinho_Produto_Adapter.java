package com.boss.analyticsacademy.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.Store_Produtos_Carrinho_Model;
import com.bumptech.glide.Glide;

import java.util.List;

public class Store_carrinho_Produto_Adapter extends RecyclerView.Adapter<Store_carrinho_Produto_Adapter.CartViewHolder> {

    private List<Store_Produtos_Carrinho_Model> cartList;
    private OnCartItemChangeListener listener;

    public interface OnCartItemChangeListener {
        void onItemRemoved(int position);
        void onQuantityChanged();
    }

    public Store_carrinho_Produto_Adapter(List<Store_Produtos_Carrinho_Model> cartList, OnCartItemChangeListener listener) {
        this.cartList = cartList;
        this.listener = listener;
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView nome, preco, quantidade;
        ImageView imagem;
        Button btnPlus, btnMinus, btnRemove;

        public CartViewHolder(View itemView) {
            super(itemView);
            nome = itemView.findViewById(R.id.txtNomeProduto);
            preco = itemView.findViewById(R.id.txtPrecoProduto);
            quantidade = itemView.findViewById(R.id.txtQuantidadeProduto);
            imagem = itemView.findViewById(R.id.imgProduto);
            btnPlus = itemView.findViewById(R.id.btnAumentarQtd);
            btnMinus = itemView.findViewById(R.id.btnDiminuirQtd);
            btnRemove = itemView.findViewById(R.id.btnRemoverProduto);
        }
    }

    @Override
    public CartViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_item_carrinho, parent, false);
        return new CartViewHolder(v);
    }

    @Override
    public void onBindViewHolder(CartViewHolder holder, int position) {
        Store_Produtos_Carrinho_Model item = cartList.get(position);

        holder.nome.setText(item.getProductName());
        holder.preco.setText("R$ " + String.format("%.2f", item.getPrice()));
        holder.quantidade.setText("Qtd: " + item.getQuantity());

        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(item.getImageUrl())
                    .placeholder(R.drawable.image5)
                    .into(holder.imagem);
        }

        holder.btnPlus.setOnClickListener(v -> {
            item.setQuantity(item.getQuantity() + 1);
            notifyItemChanged(position);
            listener.onQuantityChanged();
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (item.getQuantity() > 1) {
                item.setQuantity(item.getQuantity() - 1);
                notifyItemChanged(position);
                listener.onQuantityChanged();
            }
        });

        holder.btnRemove.setOnClickListener(v -> {
            cartList.remove(position);
            notifyItemRemoved(position);
            listener.onItemRemoved(position);
        });
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }
}
