package com.boss.analyticsacademy.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    public interface OnCartClickListener {
        void onCartClick(Product product);
    }

    public interface OnFavoriteClickListener {
        void onFavoriteClick(Product product);
    }

    private List<Product> items = new ArrayList<>();
    private final boolean isCompact;
    private final OnCartClickListener onCartClick;
    private OnFavoriteClickListener onFavoriteClick;

    public ProductAdapter(boolean isCompact, OnCartClickListener onCartClick) {
        this.isCompact = isCompact;
        this.onCartClick = onCartClick;
    }

    public ProductAdapter(OnCartClickListener onCartClick) {
        this(false, onCartClick);
    }

    public void setOnFavoriteClickListener(OnFavoriteClickListener listener) {
        this.onFavoriteClick = listener;
    }

    public void submitList(List<Product> newItems) {
        this.items = newItems != null ? newItems : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product item = items.get(position);

        holder.tvName.setText(item.getName());
        holder.tvPrice.setText(item.getFormattedPrice());
        holder.tvRating.setText(String.valueOf(item.getRating()));
        holder.tvReviewCount.setText(String.format("(%d)", item.getReviewCount()));
        holder.ivProduct.setImageResource(R.drawable.stand_image);

        // Badge
        if (item.getBadge() != null && !item.getBadge().isEmpty()) {
            holder.tvBadge.setVisibility(View.VISIBLE);
            holder.tvBadge.setText(item.getBadge());
            if (item.getBadge().equals("Frete grátis")) {
                holder.tvBadge.setBackgroundColor(Color.parseColor("#4CAF50"));
            } else if (item.getBadge().equals("Mais vendido")) {
                holder.tvBadge.setBackgroundColor(Color.parseColor("#F44336"));
            }
        } else {
            holder.tvBadge.setVisibility(View.GONE);
        }

        // Installments
        if (!isCompact) {
            holder.tvInstallments.setVisibility(View.VISIBLE);
            holder.tvInstallments.setText(item.getFormattedInstallments());
        } else {
            holder.tvInstallments.setVisibility(View.GONE);
        }

        // Favorite button
        if (!isCompact && holder.btnFavorite != null) {
            holder.btnFavorite.setVisibility(View.VISIBLE);
            holder.btnFavorite.setImageResource(R.drawable.favorite_24dp);
            holder.btnFavorite.setOnClickListener(v -> {
                if (onFavoriteClick != null) onFavoriteClick.onFavoriteClick(item);
            });
        } else if (holder.btnFavorite != null) {
            holder.btnFavorite.setVisibility(View.GONE);
        }

        // Cart button (compact mode)
        if (isCompact && holder.btnCart != null) {
            holder.btnCart.setVisibility(View.VISIBLE);
            holder.btnCart.setOnClickListener(v -> onCartClick.onCartClick(item));
        } else if (holder.btnCart != null) {
            holder.btnCart.setVisibility(View.GONE);
        }

        // Review count visibility
        if (isCompact) {
            holder.tvReviewCount.setVisibility(View.GONE);
        } else {
            holder.tvReviewCount.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProduct;
        TextView tvName;
        TextView tvPrice;
        TextView tvRating;
        TextView tvReviewCount;
        TextView tvBadge;
        TextView tvInstallments;
        ImageButton btnFavorite;
        ImageButton btnCart;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProduct = itemView.findViewById(R.id.ivProduct);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvReviewCount = itemView.findViewById(R.id.tvReviewCount);
            tvBadge = itemView.findViewById(R.id.tvBadge);
            tvInstallments = itemView.findViewById(R.id.tvInstallments);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
//            btnCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}