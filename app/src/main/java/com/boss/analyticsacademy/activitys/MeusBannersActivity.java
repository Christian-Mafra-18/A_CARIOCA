package com.boss.analyticsacademy.activitys;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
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
import java.util.Comparator;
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

        inicializacao();

        configuracao_navegationbar_statusbar();

        configurandoRecyclerAnuncios();
    }

    private void configurandoRecyclerAnuncios() {

        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL,false);
        recyclerMeusBanners.setLayoutManager(layoutManager);
        recyclerMeusBanners.setHasFixedSize(true);

        adapterMeusBanners = new AdapterMeusBanners(banners,this);
        recyclerMeusBanners.setAdapter(adapterMeusBanners);

        recuperarBannersFirebase();

        ItemTouchHelper.SimpleCallback callback =
                new ItemTouchHelper.SimpleCallback(
                        ItemTouchHelper.UP | ItemTouchHelper.DOWN,
                        0) {

                    @Override
                    public boolean onMove(@NonNull RecyclerView recyclerView,
                                          @NonNull RecyclerView.ViewHolder viewHolder,
                                          @NonNull RecyclerView.ViewHolder target) {

                        int from = viewHolder.getAdapterPosition();
                        int to = target.getAdapterPosition();

                        Collections.swap(banners, from, to);
                        adapterMeusBanners.notifyItemMoved(from, to);

                        return true;
                    }

                    @Override
                    public void clearView(@NonNull RecyclerView recyclerView,
                                          @NonNull RecyclerView.ViewHolder viewHolder) {
                        super.clearView(recyclerView, viewHolder);

                        salvarNovaOrdem();
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {

                    }
                };

        ItemTouchHelper helper = new ItemTouchHelper(callback);
        helper.attachToRecyclerView(recyclerMeusBanners);
    }
    private void salvarNovaOrdem(){

        DatabaseReference ref = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("meus_banners")
                .child(ConfiguracaoFirebase.getIdUsuario());

        for (int i = 0; i < banners.size(); i++){
            BannerModel banner = banners.get(i);

            if (banner != null && banner.getIdBanner() != null){
                banner.setOrder(i);
                ref.child(banner.getIdBanner())
                        .child("order")
                        .setValue(i);

            }
        }
    }
    private void recuperarBannersFirebase() {
        dialog = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Carregando Banners")
                .setCancelable(false)
                .build();
        dialog.show();

        bannerUsuarioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("meus_banners")
                .child(ConfiguracaoFirebase.getIdUsuario());

        bannerUsuarioRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                banners.clear();

                for (DataSnapshot ds : snapshot.getChildren()){
                    BannerModel banner = ds.getValue(BannerModel.class);
                    if (banner != null){
                        banners.add(banner);
                    }
                }

                banners.sort(Comparator.comparingInt(BannerModel::getOrder));

                adapterMeusBanners.notifyDataSetChanged();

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
        toolbar = findViewById(R.id.toolbar8);
        recyclerMeusBanners = findViewById(R.id.recyclerMeusBanners);
    }
}