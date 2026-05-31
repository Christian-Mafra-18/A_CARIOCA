package com.boss.analyticsacademy.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.bumptech.glide.Glide;

import java.util.List;

public class AdapterBanner extends RecyclerView.Adapter<AdapterBanner.MyViewHolder> {

    private List<String> listaImagens;
    private Context context;

    public AdapterBanner(List<String> listaImagens, Context context) {
        this.listaImagens = listaImagens;
        this.context = context;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_banner, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {

        int positionReal = position % listaImagens.size();
        String url = listaImagens.get(positionReal);

        // Se usar Glide (recomendado)
        Glide.with(context)
                .load(url)
                .into(holder.imageBanner);
    }

    @Override
    public int getItemCount() {
        return Integer.MAX_VALUE;
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        ImageView imageBanner;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            imageBanner = itemView.findViewById(R.id.imageBanner);
        }
    }
}