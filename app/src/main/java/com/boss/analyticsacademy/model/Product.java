package com.boss.analyticsacademy.model;

import java.util.Objects;

public class Product {
    private final int id;
    private final String name;
    private final double price;
    private final float rating;
    private final int reviewCount;
    private final String imageUrl;
    private final String badge;
    private final int installments;
    private boolean isFavorite;

    public Product(int id, String name, double price, float rating, int reviewCount,
                   String imageUrl, String badge, int installments, boolean isFavorite) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.imageUrl = imageUrl;
        this.badge = badge;
        this.installments = installments;
        this.isFavorite = isFavorite;
    }

    public Product(int id, String name, double price, float rating, int reviewCount, String imageUrl, String badge) {
        this(id, name, price, rating, reviewCount, imageUrl, badge, 12, false);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public float getRating() { return rating; }
    public int getReviewCount() { return reviewCount; }
    public String getImageUrl() { return imageUrl; }
    public String getBadge() { return badge; }
    public int getInstallments() { return installments; }
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }

    public String getFormattedPrice() {
        return String.format("R$ %.2f", price).replace(".", ",");
    }

    public String getFormattedInstallments() {
        double installmentValue = price / installments;
        return String.format("%dx de R$ %.2f", installments, installmentValue).replace(".", ",");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return id == product.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}