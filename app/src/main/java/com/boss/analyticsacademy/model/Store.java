package com.boss.analyticsacademy.model;

import java.util.Objects;

public class Store {
    private final int id;
    private final String name;
    private final int logoUrl;

    public Store(int id, String name, int logoUrl) {
        this.id = id;
        this.name = name;
        this.logoUrl = logoUrl;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getLogoUrl() { return logoUrl; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Store store = (Store) o;
        return id == store.id;
    }

    @Override
    public int hashCode() { return Objects.hash(id); }
}