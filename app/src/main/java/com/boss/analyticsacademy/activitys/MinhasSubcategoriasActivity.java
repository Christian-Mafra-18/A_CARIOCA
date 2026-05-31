package com.boss.analyticsacademy.activitys;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterMinhasCategorias;
import com.boss.analyticsacademy.adapter.GridSpacingItemDecoration;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.CategoriaModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dmax.dialog.SpotsDialog;

public class MinhasSubcategoriasActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView recyclerMinhasSubcategorias;
    private List<CategoriaModel> subcategorias = new ArrayList<>();
    private AdapterMinhasCategorias adapterMinhasCategorias;
    private DatabaseReference subcategoriaUsuarioRef;

    private android.app.AlertDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_minhas_subcategorias);

        inicializacao();

        configuracao_navegationbar_statusbar();

        configurandoRecyclerSubcategorias();
    }

    private void configurandoRecyclerSubcategorias() {

        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL,false);
        int spacingInPixels = getResources().getDimensionPixelSize(R .dimen.spacing_16); // defina isso no dimens.xml
        recyclerMinhasSubcategorias.addItemDecoration(new GridSpacingItemDecoration(2, spacingInPixels, true));
        recyclerMinhasSubcategorias.setLayoutManager(layoutManager);
        recyclerMinhasSubcategorias.setHasFixedSize(true);

        adapterMinhasCategorias = new AdapterMinhasCategorias(subcategorias,this);
        recyclerMinhasSubcategorias.setAdapter(adapterMinhasCategorias);

        recuperarSubcategoriasFirebase();
    }

    private void recuperarSubcategoriasFirebase() {
        dialog = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Carregando lista de Subcategorias")
                .setCancelable(false)
                .build();
        dialog.show();

        subcategoriaUsuarioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("minhas_subcategorias")
                .child(ConfiguracaoFirebase.getIdUsuario());

        subcategoriaUsuarioRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                subcategorias.clear();

                for (DataSnapshot ds : snapshot.getChildren()){
                    CategoriaModel categoria = ds.getValue(CategoriaModel.class);
                    if (categoria != null) {
                        subcategorias.add(categoria);
                    }
                }

                Collections.reverse(subcategorias);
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
        recyclerMinhasSubcategorias = findViewById(R.id.recyclerMinhasSubcategorias);
    }
}