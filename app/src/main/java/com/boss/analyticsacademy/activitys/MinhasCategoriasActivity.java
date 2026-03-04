package com.boss.analyticsacademy.activitys;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterMeusBanners;
import com.boss.analyticsacademy.adapter.AdapterMinhasCategorias;
import com.boss.analyticsacademy.adapter.GridSpacingItemDecoration;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.BannerModel;
import com.boss.analyticsacademy.model.CategoriaModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dmax.dialog.SpotsDialog;

public class MinhasCategoriasActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView recyclerMinhasCategorias;
    private List<CategoriaModel> categorias = new ArrayList<>();
    private AdapterMinhasCategorias adapterMinhasCategorias;
    private DatabaseReference categoriaUsuarioRef;

    private android.app.AlertDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minhas_categorias);

        categoriaUsuarioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("minhas_categorias")
                .child(ConfiguracaoFirebase.getIdUsuario());

        inicializacao();

        configuracao_navegationbar_statusbar();

        configurandoRecyclerAnuncios();
    }

    private void configurandoRecyclerAnuncios() {

        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL,false);
        int spacingInPixels = getResources().getDimensionPixelSize(R .dimen.spacing_16); // defina isso no dimens.xml
        recyclerMinhasCategorias.addItemDecoration(new GridSpacingItemDecoration(2, spacingInPixels, true));
        recyclerMinhasCategorias.setLayoutManager(layoutManager);
        recyclerMinhasCategorias.setHasFixedSize(true);

        adapterMinhasCategorias = new AdapterMinhasCategorias(categorias,this);
        recyclerMinhasCategorias.setAdapter(adapterMinhasCategorias);

        recuperarCategoriasFirebase();
    }

    private void recuperarCategoriasFirebase() {
        dialog = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Carregando lista de categorias")
                .setCancelable(false)
                .build();
        dialog.show();

        categoriaUsuarioRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                categorias.clear();

                for (DataSnapshot ds : snapshot.getChildren()){
                    CategoriaModel categoria = ds.getValue(CategoriaModel.class);
                    if (categoria != null) {
                        categorias.add(categoria);
                    }
                }

                Collections.reverse(categorias);
                adapterMinhasCategorias.notifyDataSetChanged();

                dialog.dismiss();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                dialog.dismiss();
            }
        });
    }

    private void configuracao_navegationbar_statusbar() {
        getWindow().setStatusBarColor(
                ContextCompat.getColor(this, R.color.azul)
        );

        getWindow().setNavigationBarColor(
                ContextCompat.getColor(this, R.color.gray)
        );

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void inicializacao() {
        toolbar = findViewById(R.id.toolbar11);
        recyclerMinhasCategorias = findViewById(R.id.recyclerMinhasCategorias);
    }
}