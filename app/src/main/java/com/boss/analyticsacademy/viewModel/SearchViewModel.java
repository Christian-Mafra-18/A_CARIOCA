package com.boss.analyticsacademy.viewModel;

import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.boss.analyticsacademy.model.*;
import com.boss.analyticsacademy.repository.SearchRepository;

import java.util.ArrayList;
import java.util.List;

public class SearchViewModel extends ViewModel {

    private final SearchRepository repository;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    private final MutableLiveData<SearchState> _searchState = new MutableLiveData<>(SearchState.INITIAL);
    public LiveData<SearchState> searchState = _searchState;

    private final MutableLiveData<List<RecentSearch>> _recentSearches = new MutableLiveData<>();
    public LiveData<List<RecentSearch>> recentSearches = _recentSearches;

    private final MutableLiveData<List<Category>> _mostSearched = new MutableLiveData<>();
    public LiveData<List<Category>> mostSearched = _mostSearched;

    private final MutableLiveData<List<Category>> _popularCategories = new MutableLiveData<>();
    public LiveData<List<Category>> popularCategories = _popularCategories;

    private final MutableLiveData<List<Store>> _featuredStores = new MutableLiveData<>();
    public LiveData<List<Store>> featuredStores = _featuredStores;

    private final MutableLiveData<List<String>> _suggestions = new MutableLiveData<>();
    public LiveData<List<String>> suggestions = _suggestions;

    private final MutableLiveData<List<Product>> _suggestedProducts = new MutableLiveData<>();
    public LiveData<List<Product>> suggestedProducts = _suggestedProducts;

    private final MutableLiveData<List<Product>> _searchResults = new MutableLiveData<>();
    public LiveData<List<Product>> searchResults = _searchResults;

    private final MutableLiveData<String> _currentQuery = new MutableLiveData<>("");
    public LiveData<String> currentQuery = _currentQuery;

    public SearchViewModel(SearchRepository repository) {
        this.repository = repository;
        loadInitialData();
    }

    private void loadInitialData() {
        _recentSearches.setValue(repository.getRecentSearches());
        _mostSearched.setValue(repository.getMostSearched());
        _popularCategories.setValue(repository.getPopularCategories());
        _featuredStores.setValue(repository.getFeaturedStores());
    }

    public void onQueryChanged(String query) {
        _currentQuery.setValue(query);

        // Cancel previous debounce
        if (searchRunnable != null) {
            handler.removeCallbacks(searchRunnable);
        }

        if (query.isEmpty()) {
            _searchState.setValue(SearchState.INITIAL);
            return;
        }

        _searchState.setValue(SearchState.AUTOCOMPLETE);

        // Debounce 400ms
        searchRunnable = () -> {
            _suggestions.setValue(repository.getSuggestions(query));
            List<Product> allProducts = repository.searchProducts(query);
            _suggestedProducts.setValue(allProducts.subList(0, Math.min(4, allProducts.size())));
        };
        handler.postDelayed(searchRunnable, 400);
    }

    public void onSearchAction(String query) {
        _currentQuery.setValue(query);
        _searchState.setValue(SearchState.RESULTS);
        _searchResults.setValue(repository.searchProducts(query));
    }

    public void clearSearch() {
        _currentQuery.setValue("");
        _searchState.setValue(SearchState.INITIAL);
    }

    public void removeRecentSearch(RecentSearch recentSearch) {
        List<RecentSearch> currentList = _recentSearches.getValue();
        if (currentList != null) {
            List<RecentSearch> updatedList = new ArrayList<>(currentList);
            updatedList.remove(recentSearch);
            _recentSearches.setValue(updatedList);
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (searchRunnable != null) {
            handler.removeCallbacks(searchRunnable);
        }
    }
}