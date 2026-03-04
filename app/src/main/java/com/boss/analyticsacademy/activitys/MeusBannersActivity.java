package com.boss.analyticsacademy.activitys;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterMeusBanners;
import com.boss.analyticsacademy.adapter.GridSpacingItemDecoration;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.BannerModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dmax.dialog.SpotsDialog;

public class MeusBannersActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView recyclerMeusBanners;
    private List<BannerModel> banners = new ArrayList<>();
    private AdapterMeusBanners adapterMeusBanners;
    private DatabaseReference bannerUsuarioRef;

    private android.app.AlertDialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meus_banners);

        bannerUsuarioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("meus_banners")
                .child(ConfiguracaoFirebase.getIdUsuario());

        inicializacao();

        configuracao_navegationbar_statusbar();

        configurandoRecyclerAnuncios();
    }

    private void configurandoRecyclerAnuncios() {

        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL,false);
        int spacingInPixels = getResources().getDimensionPixelSize(R .dimen.spacing_16); // defina isso no dimens.xml
        recyclerMeusBanners.addItemDecoration(new GridSpacingItemDecoration(2, spacingInPixels, true));
        recyclerMeusBanners.setLayoutManager(layoutManager);
        recyclerMeusBanners.setHasFixedSize(true);

        adapterMeusBanners = new AdapterMeusBanners(banners,this);
        recyclerMeusBanners.setAdapter(adapterMeusBanners);

        recuperarBannersFirebase();
    }

    private void recuperarBannersFirebase() {
        dialog = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Carregtando Anúncios")
                .setCancelable(false)
                .build();
        dialog.show();

        bannerUsuarioRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                banners.clear();
                for (DataSnapshot ds : snapshot.getChildren()){
                    banners.add((ds.getValue(BannerModel.class)));
                }
                Collections.reverse(banners);
                adapterMeusBanners.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        dialog.dismiss();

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
        toolbar = findViewById(R.id.toolbar8);
        recyclerMeusBanners = findViewById(R.id.recyclerMeusBanners);
    }
}