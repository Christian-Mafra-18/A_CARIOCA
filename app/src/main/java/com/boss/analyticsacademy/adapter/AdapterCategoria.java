package com.boss.analyticsacademy.adapter;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.CategoriaModel;
import com.squareup.picasso.Picasso;

import java.util.List;

public class AdapterCategoria extends RecyclerView.Adapter<AdapterCategoria.MyViewHolder> {

    private List<CategoriaModel> categorias;
    private Context context;
    private OnCategoriaClickListener listener;
    private int posicaoSelecionada = -1;

    public interface OnCategoriaClickListener {
        void onCategoriaClick(CategoriaModel categoria);
    }

    public AdapterCategoria(List<CategoriaModel> categorias, Context context, OnCategoriaClickListener listener) {
        this.categorias = categorias;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View item = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_categorias, parent, false);
        return new MyViewHolder(item);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        CategoriaModel categoria = categorias.get(position);
        holder.titulo.setText(categoria.getTitulo());

        // Carregamento de imagem otimizado
        List<String> urlFotos = categoria.getFotos();
        if (urlFotos != null && !urlFotos.isEmpty()) {
            Picasso.get()
                    .load(urlFotos.get(0))
                    .placeholder(R.drawable.stand_image)
                    .error(R.drawable.stand_image)
                    .into(holder.imgCategoriaAdapter);
        }

        // Lógica de Seleção Aprimorada
        boolean isSelected = position == posicaoSelecionada;
        applySelectionEffect(holder, isSelected);

        holder.itemView.setOnClickListener(v -> {
            int previousSelected = posicaoSelecionada;
            posicaoSelecionada = holder.getAdapterPosition();

            notifyItemChanged(previousSelected);
            notifyItemChanged(posicaoSelecionada);

            if (listener != null) {
                listener.onCategoriaClick(categoria);
            }
        });
    }

    private void applySelectionEffect(MyViewHolder holder, boolean isSelected) {
        if (isSelected) {
            // Efeito de Seleção Premium
            holder.constrainLayoutbackgroundCategoria.setBackground(
                    ContextCompat.getDrawable(context, R.drawable.background_categoria_selecionada_premium)
            );
            holder.titulo.setTypeface(null, Typeface.BOLD);
            holder.titulo.setAlpha(1.0f);

            // Animação de escala suave ao selecionar
            animateScale(holder.itemView, 1.0f, 1.05f);
        } else {
            // Estado Normal
            holder.constrainLayoutbackgroundCategoria.setBackground(
                    ContextCompat.getDrawable(context, R.drawable.background_categoria_normal)
            );
            holder.titulo.setTypeface(null, Typeface.NORMAL);
            holder.titulo.setAlpha(0.7f); // Texto levemente translúcido para foco no selecionado

            // Retorna ao tamanho original
            holder.itemView.setScaleX(1.0f);
            holder.itemView.setScaleY(1.0f);
        }
    }

    private void animateScale(View view, float from, float to) {
        ScaleAnimation anim = new ScaleAnimation(from, to, from, to,
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        anim.setDuration(200);
        anim.setFillAfter(true);
        view.startAnimation(anim);
    }

    @Override
    public int getItemCount() {
        return categorias != null ? categorias.size() : 0;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView titulo;
        private ImageView imgCategoriaAdapter;
        private ConstraintLayout constrainLayoutbackgroundCategoria;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            titulo = itemView.findViewById(R.id.textView129);
            imgCategoriaAdapter = itemView.findViewById(R.id.imageView6);
            constrainLayoutbackgroundCategoria = itemView.findViewById(R.id.constrainLayoutbackgroundCategoria);
        }
    }
}