package com.boss.analyticsacademy.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.SubcategoriaModel;
import com.squareup.picasso.Picasso;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;

public class AdapterSubcategoria extends RecyclerView.Adapter<AdapterSubcategoria.MyViewHolder> {

    private List<SubcategoriaModel> subcategorias;
    private Context context;
    private OnSubcategoriaClickListener listener;
    private int posicaoSelecionada = -1;

    public interface OnSubcategoriaClickListener {
        void onSubcategoriaClick(SubcategoriaModel subcategoria);
    }

    public AdapterSubcategoria(List<SubcategoriaModel> subcategorias, Context context, OnSubcategoriaClickListener listener) {
        this.subcategorias = subcategorias;
        this.context = context;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View item = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_subcategorias, parent, false);
        return new MyViewHolder(item);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        SubcategoriaModel subcategoria = subcategorias.get(position);
        holder.titulo.setText(subcategoria.getTitulo());

        List<String> urlFotos = subcategoria.getFotos();
        if (urlFotos != null && !urlFotos.isEmpty()) {
            Picasso.get()
                    .load(urlFotos.get(0))
                    .placeholder(R.drawable.stand_image)
                    .error(R.drawable.stand_image)
                    .into(holder.imgSubcategoria);
        }

        // Lógica de Seleção Sofisticada
        boolean isSelected = position == posicaoSelecionada;
        applySelectionEffect(holder, isSelected);

        holder.itemView.setOnClickListener(v -> {
            int previousSelected = posicaoSelecionada;
            posicaoSelecionada = holder.getAdapterPosition();

            notifyItemChanged(previousSelected);
            notifyItemChanged(posicaoSelecionada);

            if (listener != null) {
                listener.onSubcategoriaClick(subcategoria);
            }
        });
    }

    private void applySelectionEffect(MyViewHolder holder, boolean isSelected) {
        if (isSelected) {
//            // Efeito Selecionado: Borda Branca, Brilho e Escala
//            holder.containerImageSub.setBackground(
//                    ContextCompat.getDrawable(context, R.drawable.background_subcategoria_selecionada)
//            );
            holder.imgSubcategoria.setBorderColor(ContextCompat.getColor(context, android.R.color.white));
            holder.imgSubcategoria.setBorderWidth(dpToPx(2));

            holder.titulo.setTypeface(null, Typeface.BOLD);
            holder.titulo.setAlpha(1.0f);

            // Animação de entrada (Pop)
            animateScale(holder.containerImageSub, 1.0f, 1.15f);
        } else {
            // Estado Normal
            holder.containerImageSub.setBackground(null);
            holder.imgSubcategoria.setBorderColor(Color.parseColor("#33FFFFFF"));
            holder.imgSubcategoria.setBorderWidth(dpToPx(1));

            holder.titulo.setTypeface(null, Typeface.NORMAL);
            holder.titulo.setAlpha(0.6f);

            // Reset de Escala
            holder.containerImageSub.setScaleX(1.0f);
            holder.containerImageSub.setScaleY(1.0f);
        }
    }

    private void animateScale(View view, float from, float to) {
        ScaleAnimation anim = new ScaleAnimation(from, to, from, to,
                Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f);
        anim.setDuration(250);
        anim.setFillAfter(true);
        view.startAnimation(anim);
    }

    private int dpToPx(int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    @Override
    public int getItemCount() {
        return subcategorias != null ? subcategorias.size() : 0;
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        private TextView titulo;
        private FrameLayout containerImageSub;
        private CircleImageView imgSubcategoria;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            titulo = itemView.findViewById(R.id.txtsubcategoriaadapter);
            imgSubcategoria = itemView.findViewById(R.id.imagesubcategoriaadapter);
            containerImageSub = itemView.findViewById(R.id.containerImageSub);
        }
    }
}