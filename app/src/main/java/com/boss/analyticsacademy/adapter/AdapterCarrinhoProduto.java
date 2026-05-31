package com.boss.analyticsacademy.adapter;


import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;


import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.activitys.VisualizacaoProdutosActivity;
import com.boss.analyticsacademy.model.AnuncioMeuCarrinhoModel;
import com.bumptech.glide.Glide;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class AdapterCarrinhoProduto extends RecyclerView.Adapter<AdapterCarrinhoProduto.CartViewHolder> {

    private final List<AnuncioMeuCarrinhoModel> cartList;
    private final OnCartItemChangeListener listener;

    public interface OnCartItemChangeListener {
        void onItemRemoved(int position);
        void onChanged();
    }

    public AdapterCarrinhoProduto(List<AnuncioMeuCarrinhoModel> cartList, OnCartItemChangeListener listener) {
        this.cartList = cartList;
        this.listener = listener;
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView nome, preco, quantidade, btnPlus, btnMinus, txtTotalItem;
        ImageView imagem;
        View panel;
        CheckBox checkBox;

        public CartViewHolder(View itemView) {
            super(itemView);
            nome = itemView.findViewById(R.id.txtRemetente);
            preco = itemView.findViewById(R.id.txtEnderecoAdapter);
            quantidade = itemView.findViewById(R.id.txtQuantidadeProduto);
            imagem = itemView.findViewById(R.id.imgProduto);
            btnPlus = itemView.findViewById(R.id.btnAumentarQtd);
            btnMinus = itemView.findViewById(R.id.btnDiminuirQtd);
            txtTotalItem = itemView.findViewById(R.id.txtEditar);
            panel = itemView.findViewById(R.id.panel);
            checkBox = itemView.findViewById(R.id.checkBox);
        }
    }

    @Override
    public CartViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_item_carrinho, parent, false);
        return new CartViewHolder(v);
    }

    @Override
    public void onBindViewHolder(CartViewHolder holder, @SuppressLint("RecyclerView") int position) {
        AnuncioMeuCarrinhoModel anuncio = cartList.get(position);

        holder.nome.setText(anuncio.getTitulo());
        holder.quantidade.setText("Qtd: " + anuncio.getTotalItem());

        if (anuncio.getValorString() != null) {
            double valor = anuncio.getValorCentavos() / 100.0;

            NumberFormat formato = NumberFormat.getNumberInstance(new Locale("pt", "BR"));
            formato.setMinimumFractionDigits(2);
            formato.setMaximumFractionDigits(2);

            holder.preco.setText(formato.format(valor));
        }


        long totalCentavos =
                anuncio.getValorCentavos() * anuncio.getTotalItem();

        holder.txtTotalItem.setText(
                NumberFormat.getCurrencyInstance(new Locale("pt", "BR"))
                        .format(
                                BigDecimal
                                        .valueOf(totalCentavos)
                                        .divide(BigDecimal.valueOf(100))
                        )
        );


        holder.checkBox.setChecked(anuncio.getCheckedCarrinho());
        Glide.with(holder.itemView.getContext())
                .load(anuncio.getUrlImage())
                .placeholder(R.drawable.stand_image)
                .into(holder.imagem);

        holder.imagem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Context context = v.getContext();
                Intent intent = new Intent(context.getApplicationContext(), VisualizacaoProdutosActivity.class);
                intent.putExtra("estado", anuncio.getEstado());
                intent.putExtra("categoria", anuncio.getCategoria());
                intent.putExtra("id_anuncio", anuncio.getIdAnuncio());

                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        });

//        if (anuncio.getImage() != null && !anuncio.getImage().isEmpty()) {
//            Glide.with(holder.itemView.getContext())
//                    .load(anuncio.getImage())
//                    .placeholder(R.drawable.image5)
//                    .into(holder.imagem);
//        }

        holder.btnPlus.setOnClickListener(v -> {
            anuncio.setTotalItem(anuncio.getTotalItem() + 1);
            notifyItemChanged(position);
            listener.onChanged();
        });

        holder.btnMinus.setOnClickListener(v -> {
            if (anuncio.getTotalItem() == 1) {
                confirmarRemocao(holder, position);
            } else if (anuncio.getTotalItem() > 1) {
                anuncio.setTotalItem(anuncio.getTotalItem() - 1);
                notifyItemChanged(position);
                listener.onChanged();
            }
        });


        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            anuncio.setCheckedCarrinho(isChecked);
            listener.onChanged();
        });


//        holder.btnRemove.setOnClickListener(v -> {
//            cartList.remove(position);
//            notifyItemRemoved(position);
//            listener.onItemRemoved(position);
//        });
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }
    private void confirmarRemocao(CartViewHolder holder, int position) {
        new AlertDialog.Builder(holder.itemView.getContext())
                .setTitle("Remover produto?")
                .setPositiveButton("Sim", (d, w) -> {
                    AnuncioMeuCarrinhoModel anuncio = cartList.get(position);
                    // Remove do Firebase
                    anuncio.remover();
                    // Remove da lista local
                    cartList.remove(position);
                    // Atualiza RecyclerView
                    notifyItemRemoved(position);
                    // Notifica tela para recalcular total
                    listener.onItemRemoved(position);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

}
