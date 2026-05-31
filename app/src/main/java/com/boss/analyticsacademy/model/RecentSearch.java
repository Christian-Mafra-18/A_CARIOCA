package com.boss.analyticsacademy.model;
import java.util.Objects;

public class RecentSearch {
    private final int id;
    private final String query;

    public RecentSearch(int id, String query) {
        this.id = id;
        this.query = query;
    }

    public int getId() { return id; }
    public String getQuery() { return query; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RecentSearch that = (RecentSearch) o;
        return id == that.id && Objects.equals(query, that.query);
    }

    @Override
    public int hashCode() { return Objects.hash(id, query); }
}