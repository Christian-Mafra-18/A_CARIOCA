package com.boss.analyticsacademy.activitys;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterProdutos;

import com.boss.analyticsacademy.adapter.GridSpacingItemDecoration;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.AnuncioModel;
import com.boss.analyticsacademy.model.BannerModel;
import com.boss.analyticsacademy.model.Trio_catalogo_model;
import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dmax.dialog.SpotsDialog;

public class StoreActivity extends AppCompatActivity {

    private AdapterProdutos adapterAnuncios;
    private final List<AnuncioModel> listaAnuncios = new ArrayList<>();
    private final List<BannerModel> listaBanners = new ArrayList<>();
    private List<String> urlImagenBanner = new ArrayList<>();

//    private final List<Trio_catalogo_model> trioCatalogoModels = new ArrayList<>();
    private List<String> listaURLFotos = new ArrayList<>();
    private RecyclerView recyclerAnuncios;//, recyclerTrioCategorias;
    private DatabaseReference anunciosPublicosRef, bannersRef;
    private Toolbar toolbar;
    private android.app.AlertDialog dialog;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dialog = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Carregtando Anúncios")
                .setCancelable(false)
                .build();
        dialog.show();

        setContentView(R.layout.activity_store);

        inicializacao();
        configuracao_navegationbar_statusbar();

        configurandoRecyclerAnuncios();

        configurandoSlidePromocional();



//        preparaCatalogoTriplo();
//        AdapterTrioCategorias adapter2 = new AdapterTrioCategorias(trioCatalogoModels);
//        // Configura o RecyclerView
//        RecyclerView.LayoutManager layoutManager2 = new LinearLayoutManager(getApplicationContext(), LinearLayoutManager.VERTICAL, false);
//        recyclerTrioCategorias.setLayoutManager(layoutManager2);
//        recyclerTrioCategorias.setHasFixedSize(true);
//        recyclerTrioCategorias.setAdapter(adapter2);

    }

    private void inicializacao() {
        toolbar = findViewById(R.id.toolbar);
//        categoria_1 = findViewById(R.id.btnKit);
//        categoria_2 = findViewById(R.id.btnEPI);
//        categoria_3 = findViewById(R.id.btnVid);
//        categoria_4 = findViewById(R.id.btnLiv);
//        categoria_5 = findViewById(R.id.btnJal);
//        categoria_6 = findViewById(R.id.btnLab);
        //recyclerTrioCategorias = findViewById(R.id.recyclerTrioCategorias);
        recyclerAnuncios = findViewById(R.id.recyclerAnuncios);

    }
    private void configurandoRecyclerAnuncios() {

        RecyclerView.LayoutManager layoutManager = new GridLayoutManager(getApplicationContext(), 2);
        int spacingInPixels = getResources().getDimensionPixelSize(R .dimen.spacing_16);
        recyclerAnuncios.addItemDecoration(new GridSpacingItemDecoration(2, spacingInPixels, true));
        recyclerAnuncios.setLayoutManager(layoutManager);
        recyclerAnuncios.setHasFixedSize(true);
        adapterAnuncios = new AdapterProdutos(listaAnuncios, this);
        recyclerAnuncios.setAdapter(adapterAnuncios);

        recuperarProdutosFirebase();
    }

    private void recuperarProdutosFirebase() {


        anunciosPublicosRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("anuncios");

        anunciosPublicosRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaAnuncios.clear();

                for (DataSnapshot estados : snapshot.getChildren()){
                    for(DataSnapshot categorias : estados.getChildren()){
                        for(DataSnapshot anuncios : categorias.getChildren()){
                            AnuncioModel anuncio = anuncios.getValue(AnuncioModel.class);
                            if (anuncio != null) {
                                listaAnuncios.add(anuncio);
                            }
                        }
                    }
                }

                Collections.reverse(listaAnuncios);
                adapterAnuncios.notifyDataSetChanged();

                dialog.dismiss(); // 👈 AQUI
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", "Erro ao ler produtos: " + error.getMessage());
            }
        });
        dialog.dismiss();
    }
    private void configurandoSlidePromocional() {

        ImageSlider imageSlider = findViewById(R.id.slider);

        bannersRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("banners");

        bannersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                List<SlideModel> imageList = new ArrayList<>();

                for (DataSnapshot dados : snapshot.getChildren()) {
                    BannerModel banner = dados.getValue(BannerModel.class);

                    if (banner != null
                            && banner.getFotos() != null
                            && !banner.getFotos().isEmpty()) {

                        String url = banner.getFotos().get(0);

                        imageList.add(new SlideModel(
                                url,
                               // banner.getTitulo(),
                                ScaleTypes.CENTER_CROP
                        ));
                    }
                }

                if (imageList.isEmpty()) {
                    imageList.add(new SlideModel(
                            R.drawable.jogobanner,
                            ScaleTypes.CENTER_CROP
                    ));
                }

                imageSlider.setImageList(imageList);
                imageSlider.startSliding(3000);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", "Erro ao carregar banners: " + error.getMessage());
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu_store, menu); // Infla o arquivo de menu

        // Obter o item do carrinho
        MenuItem cartItem = menu.findItem(R.id.action_cart);
        View cartView = cartItem.getActionView();  // Obter o view customizado do item
        cartView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Ação para o carrinho (exemplo: abrir uma nova Activity ou Fragment)
                abrirCarrinho();
            }
        });

        // Obter o item do perfil
        MenuItem profileItem = menu.findItem(R.id.action_profile);
        View profileView = profileItem.getActionView();  // Obter o view customizado do item
        profileView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Ação para o perfil (exemplo: abrir uma nova Activity ou Fragment)
                abrirPerfil();
            }
        });

        return true;
    }
//    @Override
//    public boolean onOptionsItemSelected(MenuItem item) {
//        int id = item.getItemId();
//
//        if (id == R.id.action_cart) {
//            abrirCarrinho();
//            return true;
//        } else if (id == R.id.action_profile) {
//            abrirPerfil();
//            return true;
//        }
//        return super.onOptionsItemSelected(item);
//    }

    private void configuracao_navegationbar_statusbar() {
        getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.azul));
        getWindow().setNavigationBarColor(ContextCompat.getColor(getApplicationContext(),R.color.gray));
        setSupportActionBar(toolbar);
    }

    private void abrirCarrinho() {
        Intent intent = new Intent(getApplicationContext(), MeuCarrinhoActivity.class);
        startActivity(intent);
    }

    private void abrirPerfil() {
        Intent intent = new Intent(getApplicationContext(), AreaVendasActivity.class);
        startActivity(intent);
    }
//    private void preparaCatalogoTriplo() {
//        Trio_catalogo_model g = new Trio_catalogo_model("Com base em suas buscas","Beaker","Tubos de ensaios", "Vidro de Relógio", "50,99","32,99", "123,99",R.drawable.aniong2707,R.drawable.aniong4,R.drawable.centrifuga);
//        trioCatalogoModels.add(g);
//        g = new Trio_catalogo_model("Encontre seu KitLab ideal","Fis-Qui","Inorganic", "Spot Teste", "50,99","32,99", "123,99",R.drawable.dicrtomatodechumbo,R.drawable.teamwork,R.drawable.anion707);
//        trioCatalogoModels.add(g);
//    }

}