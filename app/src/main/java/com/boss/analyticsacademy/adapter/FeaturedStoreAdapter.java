package com.boss.analyticsacademy.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.Store;

import java.util.ArrayList;
import java.util.List;

public class FeaturedStoreAdapter extends RecyclerView.Adapter<FeaturedStoreAdapter.ViewHolder> {

    public interface OnStoreClickListener {
        void onStoreClick(Store store);
    }

    private List<Store> items = new ArrayList<>();
    private final OnStoreClickListener onStoreClick;

    public FeaturedStoreAdapter(OnStoreClickListener onStoreClick) {
        this.onStoreClick = onStoreClick;
    }

    public void submitList(List<Store> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_featured_store, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Store item = items.get(position);
        holder.tvName.setText(item.getName());
        holder.ivLogo.setImageResource(item.getLogoUrl());

        holder.itemView.setOnClickListener(v -> onStoreClick.onStoreClick(item));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivLogo;
        TextView tvName;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivLogo = itemView.findViewById(R.id.ivStoreLogo);
            tvName = itemView.findViewById(R.id.tvStoreName);
        }
    }
}