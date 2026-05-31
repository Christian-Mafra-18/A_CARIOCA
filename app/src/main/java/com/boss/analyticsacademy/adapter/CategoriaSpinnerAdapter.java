package com.boss.analyticsacademy.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.CategoriaModel;
import com.bumptech.glide.Glide;

import java.util.List;

public class CategoriaSpinnerAdapter extends ArrayAdapter<CategoriaModel> {

    private Context context;
    private List<CategoriaModel> categorias;

    public CategoriaSpinnerAdapter(@NonNull Context context, @NonNull List<CategoriaModel> categorias) {
        super(context, 0, categorias);
        this.context = context;
        this.categorias = categorias;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return initView(position, convertView, parent);
    }

    @Override
    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return initView(position, convertView, parent);
    }

    private View initView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(
                    R.layout.spinner_item_categoria,
                    parent,
                    false
            );
        }

        ImageView imageViewCategoria = convertView.findViewById(R.id.imageViewCategoria);
        TextView textViewNomeCategoria = convertView.findViewById(R.id.textViewNomeCategoria);

        CategoriaModel currentItem = getItem(position);

        if (currentItem != null) {
            // Tenta pegar a primeira foto da lista de fotos (fotos[0])
            String urlImagem = null;
            if (currentItem.getFotos() != null && !currentItem.getFotos().isEmpty()) {
                urlImagem = currentItem.getFotos().get(0);
            } else if (currentItem.getImage() != null && !currentItem.getImage().isEmpty()) {
                // Fallback para o campo image se fotos estiver vazio
                urlImagem = currentItem.getImage();
            }

            if (urlImagem != null && !urlImagem.isEmpty()) {
                Glide.with(context)
                        .load(urlImagem)
                        .into(imageViewCategoria);
            } else {
                imageViewCategoria.setImageResource(R.drawable.ic_launcher_background);
            }

            textViewNomeCategoria.setText(currentItem.getTitulo());
        }

        return convertView;
    }
}