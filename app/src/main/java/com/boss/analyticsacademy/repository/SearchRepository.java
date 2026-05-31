package com.boss.analyticsacademy.repository;

import androidx.core.content.ContextCompat;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.Category;
import com.boss.analyticsacademy.model.Product;
import com.boss.analyticsacademy.model.RecentSearch;
import com.boss.analyticsacademy.model.Store;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SearchRepository {

    public List<RecentSearch> getRecentSearches() {
        return Arrays.asList(
                new RecentSearch(1, "fone bluetooth"),
                new RecentSearch(2, "aspirador robô"),
                new RecentSearch(3, "notebook"),
                new RecentSearch(4, "livro química"),
                new RecentSearch(5, "monitor 24 polegadas")
        );
    }

    public List<Category> getMostSearched() {
        return Arrays.asList(
                new Category(1, "Fone de ouvido", R.drawable.ic_headset, false),
                new Category(2, "Smartphones", R.drawable.ic_smartphone, false),
                new Category(3, "Relógios", R.drawable.ic_relogio, false),
                new Category(4, "Teclados", R.drawable.ic_teclado, false)
        );
    }

    public List<Category> getPopularCategories() {
        return Arrays.asList(
                new Category(1, "Informática", R.drawable.ic_informatica, true),
                new Category(2, "Moda", R.drawable.ic_moda, true),
                new Category(3, "Casa e Decoração", R.drawable.casa_e_decoracao, true),
                new Category(4, "Livros", R.drawable.icon_book, true),
                new Category(5, "Beleza e Saúde", R.drawable.ic_beleza_e_saude, true),
                new Category(6, "Petshop", R.drawable.ic_petshop, true)
        );
    }

    public List<Store> getFeaturedStores() {
        return Arrays.asList(
                new Store(1, "Torra", R.drawable.ic_torra),
                new Store(2, "Kabum!", R.drawable.ic_kabum),
                new Store(3, "Samsung", R.drawable.ic_sansung),
                new Store(4, "Apple", R.drawable.ic_apple),
                new Store(5, "Casas Bahia", R.drawable.ic_casas_bahia)
        );
    }

    public List<String> getSuggestions(String query) {
        List<String> suggestions = new ArrayList<>();
        if (query.toLowerCase().contains("fone")) {
            suggestions.add("fone bluetooth");
            suggestions.add("fone bluetooth sem fio");
            suggestions.add("fone bluetooth over ear");
            suggestions.add("fone bluetooth esportivo");
            suggestions.add("fone bluetooth com cancelamento de ruído");
        } else {
            suggestions.add(query);
            suggestions.add(query + " barato");
            suggestions.add(query + " promoção");
        }
        return suggestions;
    }

    public List<Product> searchProducts(String query) {
        return Arrays.asList(
                new Product(1, "Fone Bluetooth JBL Tune 510-50", 199.90, 4.8f, 1250, "", "Frete grátis"),
                new Product(2, "Fone Bluetooth Xiaomi Redmi Buds 4", 179.90, 4.6f, 890, "", "Mais vendido"),
                new Product(3, "Fone Bluetooth QCY T13", 129.90, 4.5f, 620, "", null),
                new Product(4, "Fone Bluetooth Philips On Ear TAUH202", 159.90, 4.7f, 430, "", "Frete grátis"),
                new Product(5, "Fone Bluetooth Sony WH-CH-G10", 249.90, 4.6f, 310, "", null),
                new Product(6, "Fone Bluetooth Haylou GT1 Pro", 109.90, 4.4f, 280, "", null)
        );
    }
}