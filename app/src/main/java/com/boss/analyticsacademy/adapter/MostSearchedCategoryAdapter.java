package com.boss.analyticsacademy.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.Category;

import java.util.ArrayList;
import java.util.List;

public class MostSearchedCategoryAdapter extends RecyclerView.Adapter<MostSearchedCategoryAdapter.ViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    private List<Category> items = new ArrayList<>();
    private final OnCategoryClickListener onCategoryClick;

    public MostSearchedCategoryAdapter(OnCategoryClickListener onCategoryClick) {
        this.onCategoryClick = onCategoryClick;
    }

    public void submitList(List<Category> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_most_searched_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Category item = items.get(position);
        holder.tvName.setText(item.getName());
        holder.ivIcon.setImageResource(item.getIconUrl());
        holder.itemView.setOnClickListener(v -> onCategoryClick.onCategoryClick(item));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvName;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIcon = itemView.findViewById(R.id.ivCategoryIcon);
            tvName = itemView.findViewById(R.id.tvCategoryName);
        }
    }
}