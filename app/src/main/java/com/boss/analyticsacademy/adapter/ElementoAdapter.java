package com.boss.analyticsacademy.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.ElementoModel;

import java.util.List;

public class ElementoAdapter extends RecyclerView.Adapter<ElementoAdapter.ElementoViewHolder> {

    private Context context;
    private List<ElementoModel> elementoModels;
    private OnElementoClickListener listener;

    public ElementoAdapter(Context context, List<ElementoModel> elementoModels, OnElementoClickListener listener) {
        this.context = context;
        this.elementoModels = elementoModels;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ElementoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.adapter_item_elemento, parent, false);
        return new ElementoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ElementoViewHolder holder, int position) {
        ElementoModel elementoModel = elementoModels.get(position);

        if (elementoModel.getSimbolo().isEmpty()) {
            holder.itemView.setVisibility(View.INVISIBLE); // Ocultar itens vazios (espaços)
        } else {
            holder.simboloElemento.setText(elementoModel.getSimbolo());
            holder.simboloElemento.setContentDescription("Símbolo do elemento " + elementoModel.getNome());

            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onElementoClick(elementoModel);
            });
        }
    }

    @Override
    public int getItemCount() {
        return elementoModels.size();
    }

    public interface OnElementoClickListener {
        void onElementoClick(ElementoModel elementoModel);
    }

    public static class ElementoViewHolder extends RecyclerView.ViewHolder {

        TextView simboloElemento;

        public ElementoViewHolder(View itemView) {
            super(itemView);
            simboloElemento = itemView.findViewById(R.id.simboloElemento);
        }
    }
}
