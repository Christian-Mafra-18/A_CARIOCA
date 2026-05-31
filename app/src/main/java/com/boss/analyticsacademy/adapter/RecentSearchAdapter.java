package com.boss.analyticsacademy.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.RecentSearch;

import java.util.ArrayList;
import java.util.List;

public class RecentSearchAdapter extends RecyclerView.Adapter<RecentSearchAdapter.ViewHolder> {

    public interface OnSearchClickListener {
        void onSearchClick(String query);
    }

    public interface OnRemoveClickListener {
        void onRemoveClick(RecentSearch recentSearch);
    }

    private List<RecentSearch> items = new ArrayList<>();
    private final OnSearchClickListener onSearchClick;
    private final OnRemoveClickListener onRemoveClick;

    public RecentSearchAdapter(OnSearchClickListener onSearchClick, OnRemoveClickListener onRemoveClick) {
        this.onSearchClick = onSearchClick;
        this.onRemoveClick = onRemoveClick;
    }

    public void submitList(List<RecentSearch> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recent_search, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RecentSearch item = items.get(position);
        holder.tvQuery.setText(item.getQuery());
        holder.itemView.setOnClickListener(v -> onSearchClick.onSearchClick(item.getQuery()));
        holder.btnRemove.setOnClickListener(v -> onRemoveClick.onRemoveClick(item));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvQuery;
        ImageView btnRemove;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvQuery = itemView.findViewById(R.id.tvQuery);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }
    }
}