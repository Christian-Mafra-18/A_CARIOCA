package com.boss.analyticsacademy.activitys;


import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.SearchState;
import com.boss.analyticsacademy.repository.SearchRepository;
import com.boss.analyticsacademy.adapter.*;
import com.boss.analyticsacademy.viewModel.SearchViewModel;
import com.boss.analyticsacademy.viewModel.SearchViewModelFactory;
import com.google.android.material.tabs.TabLayout;

import java.util.Objects;

public class SearchActivity extends AppCompatActivity {

    private SearchViewModel viewModel;

    // UI components
    private Toolbar toolbarSearch;
    private EditText etSearch;
    private ImageButton btnClear;
    private TabLayout tabLayout;
    private View layoutInitial;
    private View layoutAutocomplete;
    private View layoutResults;

    // RecyclerViews
    private RecyclerView rvRecentSearches;
    private RecyclerView rvMostSearched;
    private RecyclerView rvPopularCategories;
    private RecyclerView rvFeaturedStores;
    private RecyclerView rvSuggestions;
    private RecyclerView rvSuggestedProducts;
    private RecyclerView rvResults;

    // Adapters
    private RecentSearchAdapter recentSearchAdapter;
    private MostSearchedCategoryAdapter mostSearchedCategoryAdapter;
    private PopularCategoryAdapter popularCategoryAdapter;
    private FeaturedStoreAdapter featuredStoreAdapter;
    private SuggestionAdapter suggestionAdapter;
    private ProductAdapter suggestedProductsAdapter;
    private ProductAdapter searchResultsAdapter;

    // TextViews
    private TextView tvViewAllResults;
    private TextView tvResultsCount;

    // ConstrainLayout
    private ConstraintLayout constrainFiltro;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);


        setupViewModel();
        initViews();
        configuracao_statusbar();
        setupListeners();
        setupRecyclerViews();
        observeViewModel();
    }

    private void setupViewModel() {
        SearchRepository repository = new SearchRepository();
        SearchViewModelFactory factory = new SearchViewModelFactory(repository);
        viewModel = new ViewModelProvider(this, factory).get(SearchViewModel.class);
    }

    private void initViews() {
        toolbarSearch = findViewById(R.id.toolbarSearch);
        etSearch = findViewById(R.id.etSearch);
        btnClear = findViewById(R.id.btnClear);
        tabLayout = findViewById(R.id.tabLayout);
        layoutInitial = findViewById(R.id.layoutInitial);
        layoutAutocomplete = findViewById(R.id.layoutAutocomplete);
        layoutResults = findViewById(R.id.layoutResults);

        rvRecentSearches = findViewById(R.id.rvRecentSearches);
        rvMostSearched = findViewById(R.id.rvMostSearched);
        rvPopularCategories = findViewById(R.id.rvPopularCategories);
        rvFeaturedStores = findViewById(R.id.rvFeaturedStores);
        rvSuggestions = findViewById(R.id.rvSuggestions);
        rvSuggestedProducts = findViewById(R.id.rvSuggestedProducts);


        rvResults = findViewById(R.id.rvResults);

        tvViewAllResults = findViewById(R.id.tvViewAllResults);
        tvResultsCount = findViewById(R.id.tvResultsCount);

        constrainFiltro = findViewById(R.id.constrainFiltro);


    }

    private void setupListeners() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.onQueryChanged(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                viewModel.onSearchAction(etSearch.getText().toString());
                return true;
            }
            return false;
        });

        btnClear.setOnClickListener(v -> {
            etSearch.getText().clear();
            viewModel.clearSearch();
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> onBackPressed());

        tvViewAllResults.setOnClickListener(v -> {
            String query = viewModel.currentQuery.getValue();
            viewModel.onSearchAction(query != null ? query : "");
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu_store, menu);

        // Carrinho
        MenuItem cartItem = menu.findItem(R.id.action_cart);
        View carrinho = cartItem.getActionView();
        carrinho.setOnClickListener(v -> abrirCarrinho());

        return true;
    }

    private void abrirCarrinho() {

//        if (!usuarioEstaLogado()) {
//            abrirLogin();
//            return;
//        }

        Intent intent = new Intent(
                getApplicationContext(),
                MeuCarrinhoActivity.class
        );

        startActivity(intent);
    }
    private void setupRecyclerViews() {
        // Recent Searches
        recentSearchAdapter = new RecentSearchAdapter(
                query -> {
                    etSearch.setText(query);
                    viewModel.onSearchAction(query);
                },
                recentSearch -> viewModel.removeRecentSearch(recentSearch)
        );
        rvRecentSearches.setLayoutManager(new LinearLayoutManager(this));
        rvRecentSearches.setAdapter(recentSearchAdapter);

        // Most Searched Categories (horizontal)
        mostSearchedCategoryAdapter = new MostSearchedCategoryAdapter(category -> {
            etSearch.setText(category.getName());
            viewModel.onSearchAction(category.getName());
        });
        rvMostSearched.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvMostSearched.setAdapter(mostSearchedCategoryAdapter);

        // Popular Categories
        popularCategoryAdapter = new PopularCategoryAdapter(category -> {
            etSearch.setText(category.getName());
            viewModel.onSearchAction(category.getName());
        });
        rvPopularCategories.setLayoutManager(new LinearLayoutManager(this));
        rvPopularCategories.setAdapter(popularCategoryAdapter);

        // Featured Stores (horizontal)
        featuredStoreAdapter = new FeaturedStoreAdapter(store -> {
            // Handle store click
        });
        rvFeaturedStores.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvFeaturedStores.setAdapter(featuredStoreAdapter);

        // Suggestions
        suggestionAdapter = new SuggestionAdapter(suggestion -> {
            etSearch.setText(suggestion);
            viewModel.onSearchAction(suggestion);
        });
        rvSuggestions.setLayoutManager(new LinearLayoutManager(this));
        rvSuggestions.setAdapter(suggestionAdapter);

        // Suggested Products (horizontal, compact)
        suggestedProductsAdapter = new ProductAdapter(true, product -> {
            // Handle add to cart
        });
        rvSuggestedProducts.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvSuggestedProducts.setAdapter(suggestedProductsAdapter);

        // Search Results
        searchResultsAdapter = new ProductAdapter(product -> {
            // Handle add to cart
        });
        rvResults.setLayoutManager(new LinearLayoutManager(this));
        rvResults.setAdapter(searchResultsAdapter);
    }

    private void observeViewModel() {
        viewModel.searchState.observe(this, this::updateUIState);

        viewModel.currentQuery.observe(this, query -> {
            btnClear.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
            tvViewAllResults.setText(getString(R.string.view_all_results, query));
        });

        viewModel.recentSearches.observe(this, searches -> recentSearchAdapter.submitList(searches));
        viewModel.mostSearched.observe(this, categories -> mostSearchedCategoryAdapter.submitList(categories));
        viewModel.popularCategories.observe(this, categories -> popularCategoryAdapter.submitList(categories));
        viewModel.featuredStores.observe(this, stores -> featuredStoreAdapter.submitList(stores));
        viewModel.suggestions.observe(this, suggestions -> suggestionAdapter.submitList(suggestions));
        viewModel.suggestedProducts.observe(this, products -> suggestedProductsAdapter.submitList(products));

        viewModel.searchResults.observe(this, products -> {
            searchResultsAdapter.submitList(products);
            String query = viewModel.currentQuery.getValue();
            tvResultsCount.setText(getString(R.string.results_count, String.valueOf(products.size()), query));
        });
    }

    private void configuracao_statusbar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.azul2));
            window.setNavigationBarColor(ContextCompat.getColor(this, R.color.cinza_nav_bar));
        }


        setSupportActionBar(toolbarSearch);
//        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
    }

    private void updateUIState(SearchState state) {
        layoutInitial.setVisibility(state == SearchState.INITIAL ? View.VISIBLE : View.GONE);
        layoutAutocomplete.setVisibility(state == SearchState.AUTOCOMPLETE ? View.VISIBLE : View.GONE);
        layoutResults.setVisibility(state == SearchState.RESULTS ? View.VISIBLE : View.GONE);

        constrainFiltro.setVisibility(state == SearchState.RESULTS ? View.VISIBLE : View.GONE);

        // Show tabs only in Autocomplete and Results
        tabLayout.setVisibility(state == SearchState.AUTOCOMPLETE ? View.VISIBLE : View.GONE);
    }
}