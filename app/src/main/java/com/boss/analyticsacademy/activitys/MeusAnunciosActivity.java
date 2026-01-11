package com.boss.analyticsacademy.activitys;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterMeusAnuncios;
import com.boss.analyticsacademy.adapter.AdapterProdutos;
import com.boss.analyticsacademy.adapter.GridSpacingItemDecoration;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.AnuncioModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dmax.dialog.SpotsDialog;

public class MeusAnunciosActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private RecyclerView recyclerMeusAnuncios;
    private List<AnuncioModel> anuncios = new ArrayList<>();
    private AdapterMeusAnuncios adapterMeusAnuncios;
    private DatabaseReference anuncioUsuarioRef;

    private android.app.AlertDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meus_anuncios);

        anuncioUsuarioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                        .child("meus_anuncios")
                                .child(ConfiguracaoFirebase.getIdUsuario());

        inicializacao();

        configuracao_navegationbar_statusbar();

        configurandoRecyclerAnuncios();
    }

    private void configurando_acoes_click() {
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



    private void configurandoRecyclerAnuncios() {

        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL,false);
        int spacingInPixels = getResources().getDimensionPixelSize(R .dimen.spacing_16); // defina isso no dimens.xml
        recyclerMeusAnuncios.addItemDecoration(new GridSpacingItemDecoration(2, spacingInPixels, true));
        recyclerMeusAnuncios.setLayoutManager(layoutManager);
        recyclerMeusAnuncios.setHasFixedSize(true);

        adapterMeusAnuncios = new AdapterMeusAnuncios(anuncios,this);
        recyclerMeusAnuncios.setAdapter(adapterMeusAnuncios);

        recuperarProdutosFirebase();
    }

    private void recuperarProdutosFirebase() {
        dialog = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Carregtando Anúncios")
                .setCancelable(false)
                .build();
        dialog.show();

        anuncioUsuarioRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                anuncios.clear();
                for (DataSnapshot ds : snapshot.getChildren()){
                    anuncios.add((ds.getValue(AnuncioModel.class)));
                }
                Collections.reverse(anuncios);
                adapterMeusAnuncios.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        dialog.dismiss();

    }

    private void inicializacao(){
        toolbar = findViewById(R.id.toolbar6);
        recyclerMeusAnuncios = findViewById(R.id.recyclerMeusAnuncios);
    }
}