package com.boss.analyticsacademy.viewModel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.boss.analyticsacademy.repository.SearchRepository;

public class SearchViewModelFactory implements ViewModelProvider.Factory {

    private final SearchRepository repository;

    public SearchViewModelFactory(SearchRepository repository) {
        this.repository = repository;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(SearchViewModel.class)) {
            return (T) new SearchViewModel(repository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}