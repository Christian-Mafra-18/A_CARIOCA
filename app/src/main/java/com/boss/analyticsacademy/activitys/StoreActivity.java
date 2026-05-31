package com.boss.analyticsacademy.activitys;

import static android.view.View.GONE;
import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;

import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterBanner;
import com.boss.analyticsacademy.adapter.AdapterCategoria;
import com.boss.analyticsacademy.adapter.AdapterProdutos;

import com.boss.analyticsacademy.adapter.AdapterSubcategoria;
import com.boss.analyticsacademy.adapter.GridSpacingItemDecoration;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.AnuncioModel;
import com.boss.analyticsacademy.model.BannerModel;
import com.boss.analyticsacademy.model.CategoriaModel;
import com.boss.analyticsacademy.model.EnderecoModel;
import com.boss.analyticsacademy.model.SubcategoriaModel;
import com.boss.analyticsacademy.model.UsuarioModel;
import com.boss.analyticsacademy.session.UsuarioSession;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import dmax.dialog.SpotsDialog;

import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.navigation.NavigationView;

public class StoreActivity extends AppCompatActivity {

    private AdapterProdutos adapterAnuncios;
    private AdapterCategoria adapterCategoria;
    private AdapterSubcategoria adapterSubcategoria;
    private final List<AnuncioModel> listaAnuncios = new ArrayList<>();
    private final List<CategoriaModel> listaCategorias = new ArrayList<>();
    private final List<SubcategoriaModel> listaSubcategorias = new ArrayList<>();
//    private final List<BannerModel> listaBanners = new ArrayList<>();
//    private List<String> urlImagenBanner = new ArrayList<>();
//
////    private final List<Trio_catalogo_model> trioCatalogoModels = new ArrayList<>();
//    private List<String> listaURLFotos = new ArrayList<>();
    private RecyclerView recyclerCategorias, recyclerSubcategorias, recyclerAnuncios;//, recyclerTrioCategorias;
    private DatabaseReference anunciosPublicosRef, categoriasRef, usuarioRef, enderecoRef;
    private Toolbar toolbar;
    private android.app.AlertDialog dialog;
    private CardView searchTrigger;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ViewPager2 viewPagerBanner;
    private UsuarioModel usuarioLogado;
    private final Handler sliderHandler = new Handler(Looper.getMainLooper());
    private Runnable sliderRunnable;
    private LinearLayout layoutIndicators;
    private View mainLayout;
    private ViewPager2.OnPageChangeCallback bannerCallback;
    private static final int REQUEST_LOGIN = 100;
    private EnderecoModel enderecoPadraoCache;
    private TextView txtEnderecoNav;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store);

        configurandoDialog();

        inicializacao();
        configurarNavigationBarStatusBar();
        configurandoJanela();
        configurarMenuLateral();

        carregarDadosIniciais();

//        configurarDrawer();
//        preparaCatalogoTriplo();
//        AdapterTrioCategorias adapter2 = new AdapterTrioCategorias(trioCatalogoModels);
//        // Configura o RecyclerView
//        RecyclerView.LayoutManager layoutManager2 = new LinearLayoutManager(getApplicationContext(), LinearLayoutManager.VERTICAL, false);
//        recyclerTrioCategorias.setLayoutManager(layoutManager2);
//        recyclerTrioCategorias.setHasFixedSize(true);
//        recyclerTrioCategorias.setAdapter(adapter2);

        // Correção para o erro de compilação: usando androidx.core.graphics.Insets corretamente

    }

    private void carregarDadosIniciais(){

        recuperandoUsuario();
        //recuperandoEndereco();

        configurandoRecyclerCategorias();
        configurandoRecyclerSubcategorias();
        configurandoRecyclerAnuncios();

        configurandoSlide();
    }
    private void recuperandoEndereco() {

        if (UsuarioSession.getUsuario() != null ) {
            if (UsuarioSession.getUsuario().getEnderecoPadrao() != null) {

                Toast.makeText(this, UsuarioSession.getUsuario().getNome(), Toast.LENGTH_SHORT).show();

                enderecoRef = ConfiguracaoFirebase.getFirebaseDatabase()
                        .child("usuarios")
                        .child(ConfiguracaoFirebase.getIdUsuario())
                        .child("enderecos")
                        .child(UsuarioSession.getUsuario().getEnderecoPadrao());

                enderecoRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        EnderecoModel endereco = snapshot.getValue(EnderecoModel.class);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
            }
        }

        enderecoRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("usuarios")
                .child(ConfiguracaoFirebase.getIdUsuario())
                .child("enderecos");
    }

    private void configurandoDialog() {
        dialog = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Carregando produtos...")
                .setCancelable(false)
                .build();
    }

    private void
    recuperandoUsuario() {

        String idUsuario = ConfiguracaoFirebase.getIdUsuario();

        if (idUsuario != null && !idUsuario.isEmpty()) {

            usuarioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                    .child("usuarios")
                    .child(idUsuario);

            usuarioRef.addListenerForSingleValueEvent(new ValueEventListener() {

                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {

                    UsuarioSession.setUsuario(snapshot.getValue(UsuarioModel.class));

                    atualizarDrawer();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                    UsuarioSession.setUsuario(null);

                    atualizarDrawer();
                }
            });

        } else {

            UsuarioSession.setUsuario(null);

            atualizarDrawer();
        }
    }

    private void configurarMenuLateral() {

        View headerView = navigationView.getHeaderView(0);

        LinearLayout btnEntrar, btnInicio, btnMinhasCompras,
                btnMeusFavoritos, btnNotificacao,
                btnLojasQueSigo, btnHistorico,
                btnAjuda, btnAjustesDaConta,
                btnEndereco, btnConfiguracao, btnSair;

        btnEntrar = headerView.findViewById(R.id.btnEntrarNav);
        btnInicio = headerView.findViewById(R.id.btnInicio);
        btnMinhasCompras = headerView.findViewById(R.id.btnMinhasCompras);
        btnMeusFavoritos = headerView.findViewById(R.id.btnMeusFavoritos);
        btnNotificacao = headerView.findViewById(R.id.btnNotificacao);
        btnLojasQueSigo = headerView.findViewById(R.id.btnLojasQueSigo);
        btnHistorico = headerView.findViewById(R.id.btnhistorico);
        btnAjuda = headerView.findViewById(R.id.btnAjuda);
        btnAjustesDaConta = headerView.findViewById(R.id.btnAjustesDaConta);
        btnEndereco = headerView.findViewById(R.id.btnEndereco);
        btnConfiguracao = headerView.findViewById(R.id.btnConfiguracao);
        Button btnAreaVendedor = headerView.findViewById(R.id.btnAreVendedor);
        btnSair = headerView.findViewById(R.id.btnSair);

        btnEntrar.setOnClickListener(v -> abrirLogin());

        btnInicio.setOnClickListener(v ->
                drawerLayout.closeDrawer(GravityCompat.START)
        );

        btnMinhasCompras.setOnClickListener(v ->
                executarAcaoComLogin(() -> {

//                    Intent intent = new Intent(
//                            getApplicationContext(),
//                            MinhasComprasActivity.class
//                    );
//
//                    startActivity(intent);
                })
        );

        btnMeusFavoritos.setOnClickListener(v ->
                executarAcaoComLogin(this::abrirFavoritos)
        );

        btnNotificacao.setOnClickListener(v ->
                executarAcaoComLogin(() -> {

//                    Intent intent = new Intent(
//                            getApplicationContext(),
//                            NotificacoesActivity.class
//                    );
//
//                    startActivity(intent);
                })
        );

        btnLojasQueSigo.setOnClickListener(v ->
                executarAcaoComLogin(() -> {

//                    Intent intent = new Intent(
//                            getApplicationContext(),
//                            LojasSeguidasActivity.class
//                    );
//
//                    startActivity(intent);
                })
        );

        btnHistorico.setOnClickListener(v ->
                executarAcaoComLogin(() -> {

                    Intent intent = new Intent(
                            getApplicationContext(),
                            HistoricoActivity.class
                    );

                    startActivity(intent);
                })
        );

        btnAjuda.setOnClickListener(v -> abrirAreaSuporte());

        btnAjustesDaConta.setOnClickListener(v ->
                executarAcaoComLogin(() -> {

//                    Intent intent = new Intent(
//                            getApplicationContext(),
//                            AjustesContaActivity.class
//                    );

//                    startActivity(intent);
                })
        );

        btnEndereco.setOnClickListener(v ->
                executarAcaoComLogin(() -> {

//                    Intent intent = new Intent(
//                            getApplicationContext(),
//                            EnderecosActivity.class
//                    );

//                    startActivity(intent);
                })
        );

        btnConfiguracao.setOnClickListener(v ->
                executarAcaoComLogin(() -> {

//                    Intent intent = new Intent(
//                            getApplicationContext(),
//                            ConfiguracoesActivity.class
//                    );

//                    startActivity(intent);
                })
        );

        if (UsuarioSession.getUsuario() != null && UsuarioSession.getUsuario().isAdmin()) {
            btnAreaVendedor.setText("ÁREA DO VENDEDOR");
            btnAreaVendedor.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent intent = new Intent(getApplicationContext(), AreaVendasActivity.class);
                    startActivity(intent);
                }
            });
        } else {
            btnAreaVendedor.setText("ANUNCIE AQUI");
            btnAreaVendedor.setOnClickListener(v ->
                    executarAcaoComLogin(this::cadastrarVendedor)
            );
        }

        btnSair.setOnClickListener(v -> {

            if (!usuarioEstaLogado()) {
                abrirLogin();
                return;
            }

            new AlertDialog.Builder(StoreActivity.this)
                    .setTitle("Sair da conta")
                    .setMessage("Deseja realmente sair?")
                    .setCancelable(true)

                    .setPositiveButton("Sim", (dialogInterface, which) -> {

                        ConfiguracaoFirebase
                                .getFirebaseAutentificacao()
                                .signOut();

                        UsuarioSession.setUsuario(null);

                        atualizarDrawer();

                        drawerLayout.closeDrawers();
                    })

                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }


    private void atualizarDrawer() {

        View headerView = navigationView.getHeaderView(0);

        ImageView foto = headerView.findViewById(R.id.imageViewDrawer);
        TextView nome = headerView.findViewById(R.id.txtNomeDrawer);
        TextView email = headerView.findViewById(R.id.txtEmailDrawer);
        Button btnAreaVendedor = headerView.findViewById(R.id.btnAreVendedor);

        LinearLayout btnEntrar = headerView.findViewById(R.id.btnEntrarNav);

        btnEntrar.setVisibility(
                usuarioEstaLogado() ? GONE : VISIBLE
        );

        btnAreaVendedor.setVisibility(VISIBLE);

        if (UsuarioSession.getUsuario() != null) {

            String fotoUsuario = UsuarioSession.getUsuario().getFoto();

            if (fotoUsuario != null && !fotoUsuario.isEmpty()) {

                Glide.with(this)
                        .load(fotoUsuario)
                        .placeholder(R.drawable.user_padrao)
                        .error(R.drawable.user_padrao)
                        .circleCrop()
                        .into(foto);

            } else {
                foto.setImageResource(R.drawable.user_padrao);
            }

            nome.setText(UsuarioSession.getUsuario().getNome());
            email.setText(UsuarioSession.getUsuario().getEmail());


        } else {

            foto.setImageResource(R.drawable.carioca_logo);

            nome.setText("A CARIOCA");
            email.setText("Entre e aproveite!");

            btnAreaVendedor.setText("Entre na sua conta");

            btnAreaVendedor.setOnClickListener(v -> abrirLogin());
        }
    }

    private void executarAcaoComLogin(Runnable acao) {

        if (!usuarioEstaLogado()) {

            abrirLogin();
            drawerLayout.closeDrawers();
            return;
        }

        acao.run();
    }
    /**
    private void configurarDrawer() {
        // ITEM SELECIONADO PADRÃO
        navigationView.setCheckedItem(R.id.nav_inicio);

        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_inicio) {

            } else if (id == R.id.nav_ajuda) {

            } else if (id == R.id.nav_compras) {

            } else if (id == R.id.nav_notificacoes) {

            } else if (id == R.id.nav_favoritos) {

            } else if (id == R.id.nav_lojas) {

            } else if (id == R.id.nav_historico) {

            } else if (id == R.id.nav_logout) {


            }

            navigationView.setCheckedItem(id);

            drawerLayout.closeDrawer(GravityCompat.START);
            return true;
        });
    }
     **/

    private void configurandoRecyclerSubcategorias() {
//        dialog.show();

        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL,false);
        recyclerSubcategorias.setLayoutManager(layoutManager);
        recyclerSubcategorias.setHasFixedSize(true);
        adapterSubcategoria = new AdapterSubcategoria(listaSubcategorias, this, categoria -> {
            recuperarProdutosFirebase(categoria.getTitulo());
        });
        recyclerSubcategorias.setAdapter(adapterSubcategoria);
        recuperarSubcategoriasFirebase();
    }
    private void recuperarSubcategoriasFirebase() {

        categoriasRef = ConfiguracaoFirebase.getFirebaseDatabase().child("subcategorias");
        categoriasRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaSubcategorias.clear();
                for (DataSnapshot subcategorias : snapshot.getChildren()) {
                    SubcategoriaModel subcategoria = subcategorias.getValue(SubcategoriaModel.class);
                    if (subcategoria != null) {
                        listaSubcategorias.add(subcategoria);
                    }
                }
////                //Collections.reverse(listaCategorias);
////                Collections.sort(listaSubcategorias, (c1, c2) ->
////                        c2.getTitulo().compareToIgnoreCase(c1.getTitulo())
//                );
                adapterSubcategoria.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", "Erro ao ler categorias: " + error.getMessage());
            }
        });
    }
    private void configurandoRecyclerCategorias() {
//        dialog.show();

        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL,false);
        recyclerCategorias.setLayoutManager(layoutManager);
        recyclerCategorias.setHasFixedSize(true);
        adapterCategoria = new AdapterCategoria(listaCategorias, this, categoria -> {
            recuperarProdutosFirebase(categoria.getTitulo());
        });
        recyclerCategorias.setAdapter(adapterCategoria);
        recuperarCategoriasFirebase();
    }
    private void recuperarCategoriasFirebase() {

        categoriasRef = ConfiguracaoFirebase.getFirebaseDatabase().child("categorias");
        categoriasRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaCategorias.clear();
                for (DataSnapshot categorias : snapshot.getChildren()) {
                    CategoriaModel categoria = categorias.getValue(CategoriaModel.class);
                    if (categoria != null) {
                        listaCategorias.add(categoria);
                    }
                }
                //Collections.reverse(listaCategorias);
                Collections.sort(listaCategorias, (c1, c2) ->
                        c2.getTitulo().compareToIgnoreCase(c1.getTitulo())
                );
                adapterCategoria.notifyDataSetChanged();
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", "Erro ao ler categorias: " + error.getMessage());
            }
        });
    }
    private void recuperarProdutosFirebase(String categoriaSelecionada) {
        anunciosPublicosRef = ConfiguracaoFirebase
                .getFirebaseDatabase()
                .child("anuncios");

        anunciosPublicosRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                listaAnuncios.clear();
                try {
                    if (categoriaSelecionada == null) {
                        for (DataSnapshot estados : snapshot.getChildren()) {
                            for (DataSnapshot categorias : estados.getChildren()) {
                                for (DataSnapshot anuncios : categorias.getChildren()) {

                                    AnuncioModel anuncio = anuncios.getValue(AnuncioModel.class);
                                    if (anuncio != null && anuncio.isAtivo() && anuncio.getEstoque() > 0) {
                                        listaAnuncios.add(anuncio);
                                    }
                                }
                            }
                        }

                    } else {

                        for (DataSnapshot estados : snapshot.getChildren()) {
                            for (DataSnapshot categorias : estados.getChildren()) {
                                String nomeCategoria = categorias.getKey();
                                if (categoriaSelecionada != null && categoriaSelecionada.trim().equalsIgnoreCase(nomeCategoria.trim())) {
                                    for (DataSnapshot anuncios : categorias.getChildren()) {
                                        AnuncioModel anuncio = anuncios.getValue(AnuncioModel.class);
                                        if (anuncio != null && anuncio.isAtivo() && anuncio.getEstoque() > 0) {
                                            listaAnuncios.add(anuncio);
                                        }
                                    }
                                }
                            }
                        }
                    }

                } catch (Exception e) {
                    Log.e("FIREBASE", "Erro ao carregar anúncios", e);
                }

                Collections.shuffle(listaAnuncios);
                adapterAnuncios.notifyDataSetChanged();

                if (dialog != null && dialog.isShowing()) {
                    dialog.dismiss();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", error.getMessage());
                if(dialog != null && dialog.isShowing()){
                    dialog.dismiss();
                }
            }

        });
    }

    private void configurandoRecyclerAnuncios() {

        if (!isFinishing() && dialog != null && !dialog.isShowing()) {
            dialog.show();
        }


        RecyclerView.LayoutManager layoutManager = new GridLayoutManager(getApplicationContext(), 2);
        int spacingInPixels = getResources().getDimensionPixelSize(R .dimen.spacing_16);

        if (recyclerAnuncios.getItemDecorationCount() == 0) {
            recyclerAnuncios.addItemDecoration(
                    new GridSpacingItemDecoration(2, spacingInPixels, true)
            );
        }

        recyclerAnuncios.setItemViewCacheSize(20);

        recyclerAnuncios.setLayoutManager(layoutManager);
        recyclerAnuncios.setHasFixedSize(true);

        ArrayList<String> cuponsList = new ArrayList<>(Arrays.asList("10", "15"));
        adapterAnuncios = new AdapterProdutos(listaAnuncios, this, cuponsList);

        recyclerAnuncios.setAdapter(adapterAnuncios);

        recuperarProdutosFirebase(null);
    }

    private void inicializacao() {

        //recyclerTrioCategorias = findViewById(R.id.recyclerTrioCategorias);

        toolbar = findViewById(R.id.toolbar);
        recyclerCategorias = findViewById(R.id.recyclerCategorias);
        recyclerSubcategorias = findViewById(R.id.recyclerSubcategorias);
        recyclerAnuncios = findViewById(R.id.recyclerAnuncios);
        searchTrigger = findViewById(R.id.cardSearchTrigger);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        layoutIndicators = findViewById(R.id.layoutIndicators);
        viewPagerBanner = findViewById(R.id.viewPagerBanner);
        txtEnderecoNav = findViewById(R.id.txtEnderecoNav);

        mainLayout = findViewById(R.id.main_chat);

    }
    private void configurandoSlide() {

        DatabaseReference ref = ConfiguracaoFirebase
                .getFirebaseDatabase()
                .child("banners");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                List<String> listaImagens = new ArrayList<>();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    BannerModel banner = ds.getValue(BannerModel.class);

                    if (banner != null &&
                            banner.isAtivo() &&
                            banner.getFotos() != null &&
                            !banner.getFotos().isEmpty()) {

                        listaImagens.add(banner.getFotos().get(0));
                    }
                }

                if (listaImagens.isEmpty()) {
                    // fallback local
                    listaImagens.add("android.resource://" + getPackageName() + "/" + R.drawable.banner_primeiro_banner);
                }

                RecyclerView recyclerView = (RecyclerView) viewPagerBanner.getChildAt(0);
                recyclerView.setClipToPadding(false);
                recyclerView.setClipChildren(false);
                recyclerView.setOverScrollMode(RecyclerView.OVER_SCROLL_NEVER);

                AdapterBanner adapter = new AdapterBanner(listaImagens, getApplicationContext());

                setupIndicators(listaImagens.size());
                setCurrentIndicator(0);


                sliderRunnable = () -> {
                    int currentItem = viewPagerBanner.getCurrentItem();
                    viewPagerBanner.setCurrentItem(currentItem + 1, true);
                };

                bannerCallback = new ViewPager2.OnPageChangeCallback() {
                    @Override
                    public void onPageSelected(int position) {
                        super.onPageSelected(position);

                        int realPosition = position % listaImagens.size();
                        setCurrentIndicator(realPosition);

                        sliderHandler.removeCallbacks(sliderRunnable);
                        sliderHandler.postDelayed(sliderRunnable, 4000);
                    }
                };

                viewPagerBanner.registerOnPageChangeCallback(bannerCallback);

                viewPagerBanner.setAdapter(adapter);
                viewPagerBanner.setCurrentItem(1000, false);

                // efeito preview (já estava certo)
                viewPagerBanner.setClipToPadding(false);
                viewPagerBanner.setClipChildren(false);
                viewPagerBanner.setOffscreenPageLimit(3);

                viewPagerBanner.setPageTransformer((page, position) -> {
                    float scale = 0.8f + (1 - Math.abs(position)) * 0.2f;
                    page.setScaleY(scale);
                    page.setScaleX(scale);

                    //page.setAlpha(0.5f + (1 - Math.abs(position)) * 0.5f);

                    page.setTranslationX(-position * 60); //  cria espaçamento lateral real
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", "Erro ao carregar banners", error.toException());
            }
        });
    }



    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_LOGIN && resultCode == RESULT_OK) {

            recuperandoUsuario();
            atualizarDrawer();
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        if (sliderRunnable != null) {
            sliderHandler.postDelayed(sliderRunnable, 3000);
        }
        atualizarDrawer();
        configurarMenuLateral();
    }

    @Override
    protected void onPause() {
        super.onPause();

        if (sliderRunnable != null) {
            sliderHandler.removeCallbacks(sliderRunnable);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (sliderRunnable != null) {
            sliderHandler.removeCallbacks(sliderRunnable);
        }

        if (viewPagerBanner != null && bannerCallback != null) {
            viewPagerBanner.unregisterOnPageChangeCallback(bannerCallback);
        }
    }

    private void setupIndicators(int count) {
        ImageView[] indicators = new ImageView[count];

        layoutIndicators.removeAllViews();

        for (int i = 0; i < count; i++) {
            indicators[i] = new ImageView(this);
            indicators[i].setImageDrawable(ContextCompat.getDrawable(this, R.drawable.indicator_inactive));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(16, 16);
            params.setMargins(4, 0, 4, 0);
            indicators[i].setLayoutParams(params);

            layoutIndicators.addView(indicators[i]);
        }
    }

    private void setCurrentIndicator(int position) {
        int childCount = layoutIndicators.getChildCount();

        for (int i = 0; i < childCount; i++) {
            ImageView imageView = (ImageView) layoutIndicators.getChildAt(i);
            if (i == position) {
                imageView.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.indicator_active));
            } else {
                imageView.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.indicator_inactive));
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar_menu_store, menu);

        // Campo de Busca
        searchTrigger.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Abre a tela de busca real
                Intent intent = new Intent(getApplicationContext(), SearchActivity.class);
                startActivity(intent);

                // Dica: use uma transição suave para parecer que o campo expandiu
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            }
        });

        // Carrinho
        MenuItem cartItem = menu.findItem(R.id.action_cart);
        View carrinho = cartItem.getActionView();
        carrinho.setOnClickListener(v -> abrirCarrinho());

        return true;
    }

    private void configurandoJanela() {
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout, (v, insets) -> {
            Insets systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            // Ajusta o padding da Toolbar para não ficar sob a StatusBar
            toolbar.setPadding(
                    toolbar.getPaddingLeft(),
                    systemBarsInsets.top,
                    toolbar.getPaddingRight(),
                    toolbar.getPaddingBottom()
            );
            // Ajusta o padding do RecyclerView para não ficar sob a NavigationBar
            drawerLayout.setPadding(
                    recyclerAnuncios.getPaddingLeft(),
                    recyclerAnuncios.getPaddingTop(),
                    recyclerAnuncios.getPaddingRight(),
                    systemBarsInsets.bottom
            );

            return insets;
        });
    }

    private void configurarNavigationBarStatusBar() {
        if (Build.VERSION.SDK_INT >= 19 && Build.VERSION.SDK_INT < 21) {
            setWindowsFlag(this, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, true);
        }
        if (Build.VERSION.SDK_INT >= 19) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
        if (Build.VERSION.SDK_INT >= 21) { // Changed from < 2 to >= 21 for correct API level check
            setWindowsFlag(this, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, false);
            getWindow().setStatusBarColor(Color.TRANSPARENT);
        }
        getWindow().setStatusBarColor(ContextCompat.getColor(getApplicationContext(), R.color.transparente));
        getWindow().setNavigationBarColor(ContextCompat.getColor(getApplicationContext(), R.color.cinza_nav_bar));

        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
    }
    private static void setWindowsFlag(Activity activity, final int Bits, Boolean on) {
        Window win = activity.getWindow();
        WindowManager.LayoutParams winParms = win.getAttributes();
        if(on){
            winParms.flags |= Bits;
        }else{
            winParms.flags &= ~Bits;
        }
        win.setAttributes(winParms);
    }

//    private void configuracao_navegationbar_statusbar() {
//
//        setSupportActionBar(toolbar);
//
//        // Configura a cor da Status Bar e Navigation Bar para versões antigas
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//            Window window = getWindow();
//            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
//            window.setStatusBarColor(ContextCompat.getColor(this, R.color.azul));
//            window.setNavigationBarColor(ContextCompat.getColor(this, R.color.gray));
//        }
//
//        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
//                this,
//                drawerLayout,
//                toolbar,
//                R.string.navigation_drawer_open,
//                R.string.navigation_drawer_close
//        );
//
//        drawerLayout.addDrawerListener(toggle);
//        toggle.syncState();
//    }
    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
    private void abrirCarrinho() {

        if (!usuarioEstaLogado()) {
            abrirLogin();
            return;
        }

        Intent intent = new Intent(
                getApplicationContext(),
                MeuCarrinhoActivity.class
        );

        startActivity(intent);
    }
    private void abrirPainelVendedor() {
        if (!usuarioEstaLogado()) {
            abrirLogin();
            return;
        }
        Intent intent = new Intent(getApplicationContext(), AreaVendasActivity.class);
        startActivity(intent);
    }
    private void abrirAreaSuporte() {
        Intent intent = new Intent(getApplicationContext(), AjudaSuporteActivity.class);
        startActivity(intent);
    }

    private void cadastrarVendedor() {
        if (!usuarioEstaLogado()) {
            abrirLogin();
            return;
        }

        Intent intent = new Intent(getApplicationContext(), CadastroVendedorActivity.class);
        startActivity(intent);
    }
    private void abrirFavoritos() {
        if (!usuarioEstaLogado()) {
            abrirLogin();
            return;
        }
        Intent intent = new Intent(getApplicationContext(), MeusFavoritadosActivity.class);
        startActivity(intent);
    }

    private boolean usuarioEstaLogado() {
        return UsuarioSession.getUsuario() != null;
    }

    private void abrirLogin() {
        Intent intent = new Intent(StoreActivity.this, CadastroActivity.class);
        startActivityForResult(intent, REQUEST_LOGIN);
    }


//    private void preparaCatalogoTriplo() {
//        Trio_catalogo_model g = new Trio_catalogo_model("Com base em suas buscas","Beaker","Tubos de ensaios", "Vidro de Relógio", "50,99","32,99", "123,99",R.drawable.aniong2707,R.drawable.aniong4,R.drawable.centrifuga);
//        trioCatalogoModels.add(g);
//        g = new Trio_catalogo_model("Encontre seu KitLab ideal","Fis-Qui","Inorganic", "Spot Teste", "50,99","32,99", "123,99",R.drawable.dicrtomatodechumbo,R.drawable.teamwork,R.drawable.anion707);
//        trioCatalogoModels.add(g);
//    }

}