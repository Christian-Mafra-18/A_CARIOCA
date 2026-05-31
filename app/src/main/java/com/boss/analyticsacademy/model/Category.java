package com.boss.analyticsacademy.model;


import java.util.Objects;

public class Category {
    private final int id;
    private final String name;
    private final int iconUrl;
    private final boolean isPopular;

    public Category(int id, String name, int iconUrl, boolean isPopular) {
        this.id = id;
        this.name = name;
        this.iconUrl = iconUrl;
        this.isPopular = isPopular;
    }

    public Category(int id, String name) {
        this(id, name, 0, false);
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getIconUrl() { return iconUrl; }
    public boolean isPopular() { return isPopular; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Category category = (Category) o;
        return id == category.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}