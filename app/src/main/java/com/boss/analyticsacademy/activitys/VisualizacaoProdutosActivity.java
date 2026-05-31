package com.boss.analyticsacademy.activitys;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Intent;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterComentarios;
import com.boss.analyticsacademy.adapter.AdapterProdutos;
import com.boss.analyticsacademy.adapter.AdapterProdutosMesmaLoja;
import com.boss.analyticsacademy.adapter.GridSpacingItemDecoration;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.AnuncioMeuCarrinhoModel;
import com.boss.analyticsacademy.model.AnuncioModel;
import com.boss.analyticsacademy.model.ComentariosModel;
import com.boss.analyticsacademy.model.UsuarioModel;
import com.boss.analyticsacademy.session.UsuarioSession;
import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class VisualizacaoProdutosActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private Button btnAddCarrinho, btnChat, btnCompra;
    private String nome;
    private String descricao;
    private String categoria;
    private String estado;
    private double preco;
    private int estoque;
    private String marca;
    private String urlFotos;
    private int imagen;
    private String sku;
    private double peso;
    private AnuncioModel.Dimensoes dimensoes;
    private boolean ativo;
    private String dataCriacao;
    private String dataAtualizacao;

    private TextView txtNomeProduto, txtPrecoVisualizacao, txtAvaliacao, txtDescricaoProduto, txtVendidos, textEndereçoEntrega, txtVerTudoFeedBack, txtVerTudoDescricao, txtBell;
    private RecyclerView recyclerViewComentarios, recyclerViewprodutosMesmaLoja, recyclerViewProdutosSemelhantes;
    private DatabaseReference anuncioRef, comentariosRef, anuncioMesmoLojaRef;
    private DatabaseReference carrinhoRef;
    private List<SlideModel> imageList = new ArrayList<>(); // Create image list
    private final List<ComentariosModel> listaComentarios = new ArrayList<>();
    private final List<AnuncioModel> listaAnuncioMesmaLoja = new ArrayList<>();
    private final List<AnuncioModel> listaAnunciosSemelhantes= new ArrayList<>();


    private android.app.AlertDialog dialog;
    private AnuncioMeuCarrinhoModel meuCarrinhoModel;
    private AdapterComentarios adapterComentario;
    private AdapterProdutosMesmaLoja adapterProdutosMesmaLoja;
    private AnuncioModel anuncio;
    private UsuarioModel usuarioLogado;
    private TextView btnSeguirLoja;
    private CardView cardViewFeedBack;
    private ConstraintLayout constraintLayoutDescricao;
    boolean verTudoExpandido = false;
    private boolean estaSeguindo = false;
    private ValueEventListener seguirListener;

    private SoundPool soundPool;
    private int somSino;
    private View mainLayout;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        anuncio = (AnuncioModel) getIntent().getSerializableExtra("anuncio");
        usuarioLogado = UsuarioSession.getUsuario();

        setContentView(R.layout.activity_visualizacao_produtos);
        inicializar();
        initSom();
        configuracao_navegationbar_statusbar();

        recuperandoInformaesAnuncio();

        configurando_botoes();

        configurandoRecyclerComentarios();

        configurandoRecyclerViewProdutosdaMesmaLoja();

        if (anuncio != null && anuncio.getIdVendedor() != null) {

            String vendedorId = anuncio.getIdVendedor();

            seguirListener = new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    atualizarBotaoSeguir(snapshot.exists());
                    //btnSeguirLoja.setEnabled(true);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    //btnSeguirLoja.setEnabled(true);
                }
            };

            usuarioLogado.estaSeguindo(vendedorId, seguirListener);
        }

        configurandoRecyclerProdutosSemelhantes();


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
            mainLayout.setPadding(
                    mainLayout.getPaddingLeft(),
                    mainLayout.getPaddingTop(),
                    mainLayout.getPaddingRight(),
                    systemBarsInsets.bottom
            );

            return insets;
        });
    }

    private void configurandoRecyclerProdutosSemelhantes() {
        AdapterProdutos adapterProdutosSemelhantes = new AdapterProdutos(listaAnunciosSemelhantes, this, null);
        
        RecyclerView.LayoutManager layoutManager = new GridLayoutManager(this,2);
        int spacingInPixels = getResources().getDimensionPixelSize(R .dimen.spacing_16);
        recyclerViewProdutosSemelhantes.addItemDecoration(new GridSpacingItemDecoration(2, spacingInPixels, true));


        recyclerViewProdutosSemelhantes.setLayoutManager(layoutManager);
        recyclerViewProdutosSemelhantes.setHasFixedSize(true);
        recyclerViewProdutosSemelhantes.setAdapter(adapterProdutosSemelhantes);

        recuperarProdutosSemelhantes();
    }

    private void recuperarProdutosSemelhantes() {
    }

    private void initSom() {
        soundPool = new SoundPool.Builder()
                .setMaxStreams(1)
                .build();

        somSino = soundPool.load(this, R.raw.sino, 1);
    }
    private void recuperandoInformacoesVendedor(String vendedorId, UsuarioCallback callback){

        if (vendedorId == null) {
            callback.onError("ID do vendedor é nulo");
            return;
        }

        DatabaseReference ref = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("usuarios")
                .child(vendedorId);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                UsuarioModel vendedor = snapshot.getValue(UsuarioModel.class);

                if (vendedor != null) {
                    callback.onSuccess(vendedor);
                } else {
                    callback.onError("Vendedor não encontrado");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public interface UsuarioCallback {
        void onSuccess(UsuarioModel usuario);
        void onError(String erro);
    }

    private void configurandoRecyclerViewProdutosdaMesmaLoja() {
//        RecyclerView.LayoutManager layoutManager =
//                new GridLayoutManager(this, 3, RecyclerView.VERTICAL, false);
//
//        recyclerViewprodutosMesmaLoja.addItemDecoration(
//                new GridSpacingItemDecoration(2, 16, true)
//        );

        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL,false);


        recyclerViewprodutosMesmaLoja.setLayoutManager(layoutManager);
        recyclerViewprodutosMesmaLoja.setHasFixedSize(true);


        adapterProdutosMesmaLoja = new AdapterProdutosMesmaLoja(listaAnuncioMesmaLoja, this);
        recyclerViewprodutosMesmaLoja.setAdapter(adapterProdutosMesmaLoja);

        recuperarProdutosMesmaLojaFirebase();
    }

    private void recuperarProdutosMesmaLojaFirebase() {

        if (anuncio == null || anuncio.getIdVendedor() == null) return;

        String vendedorId = anuncio.getIdVendedor();

        DatabaseReference ref = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("indice_anuncios_por_vendedor")
                .child(vendedorId);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                listaAnuncioMesmaLoja.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {

                    String idAnuncio = ds.getKey();

                    if (idAnuncio.equals(anuncio.getIdAnuncio())) continue;

                    buscarAnuncioDireto(idAnuncio);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", error.getMessage());
            }
        });
    }

    private void buscarAnuncioDireto(String idAnuncio) {
        if (idAnuncio == null) return;

        DatabaseReference ref = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("anuncios_detalhe")
                .child(idAnuncio);

        Log.d("DEBUG", "BUSCANDO ID: " + idAnuncio);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                AnuncioModel item = snapshot.getValue(AnuncioModel.class);

                if (item != null) {
                    listaAnuncioMesmaLoja.add(item);
                    adapterProdutosMesmaLoja.notifyItemInserted(listaAnuncioMesmaLoja.size() - 1);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", error.getMessage());
            }
        });
    }

    private void configurandoRecyclerComentarios() {
//        txtVerTudoFeedBack.setVisibility(INVISIBLE);

        RecyclerView.LayoutManager layoutManager =
                new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);

        recyclerViewComentarios.setLayoutManager(layoutManager);
        recyclerViewComentarios.setHasFixedSize(true);

        adapterComentario = new AdapterComentarios(this, listaComentarios);
        recyclerViewComentarios.setAdapter(adapterComentario);

        recuperarComentariosFirebase();

    }

    private void recuperarComentariosFirebase() {

        if (anuncio == null) return;

        comentariosRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("anuncios")
                .child(anuncio.getEstado())
                .child(anuncio.getCategoria())
                .child(anuncio.getIdAnuncio())
                .child("comentarios");

        comentariosRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                listaComentarios.clear();

                for (DataSnapshot dados : snapshot.getChildren()) {

                    ComentariosModel comentario =
                            dados.getValue(ComentariosModel.class);

                    if (comentario != null) {
                        listaComentarios.add(comentario);
                    }
                }


                // Ordenar do mais recente
                Collections.reverse(listaComentarios);



                if (listaComentarios.size()<=2) txtVerTudoFeedBack.setVisibility(GONE);

                adapterComentario.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", "Erro ao carregar comentários: " + error.getMessage());
            }
        });
    }

    private void configurando_botoes() {

        btnChat.setOnClickListener(view -> {

            String vendedorId = anuncio.getIdVendedor();

            if (vendedorId == null) {
                Toast.makeText(this, "Vendedor inválido", Toast.LENGTH_SHORT).show();
                return;
            }

            recuperandoInformacoesVendedor(vendedorId, new UsuarioCallback() {
                @Override
                public void onSuccess(UsuarioModel vendedor) {

                    Intent intent = new Intent(getApplicationContext(), ChatActivity.class);

                    //  vendedor
                    intent.putExtra("conversar_com", vendedor);
                    intent.putExtra("posicao_dialogante","vendedor");

                    //  produto
                    intent.putExtra("produto_id", anuncio.getIdAnuncio());
                    intent.putExtra("produto_nome", anuncio.getTitulo());

                    if (anuncio.getFotos() != null && !anuncio.getFotos().isEmpty()) {
                        intent.putExtra("produto_foto", anuncio.getFotos().get(0));
                    }

                    intent.putExtra("produto_preco", anuncio.getValorCentavos());

                    startActivity(intent);
                }

                @Override
                public void onError(String erro) {
                    Toast.makeText(getApplicationContext(), erro, Toast.LENGTH_SHORT).show();
                }
            });

        });

        //  manter seu botão de carrinho
        btnAddCarrinho.setOnClickListener(view -> {
            adicionandoProdutoNoCarrinho();
            Toast.makeText(
                    getApplicationContext(),
                    "Produto adicionado ao carrinho",
                    Toast.LENGTH_SHORT
            ).show();
        });


        txtVerTudoDescricao.setOnClickListener(view -> {
            if (verTudoExpandido) {
                txtDescricaoProduto.setMaxLines(5);
                txtVerTudoDescricao.setText("Ver mais");
                constraintLayoutDescricao.setVisibility(VISIBLE);
            } else {
                constraintLayoutDescricao.setVisibility(GONE);
                txtDescricaoProduto.setMaxLines(Integer.MAX_VALUE);
                txtVerTudoDescricao.setText("Ver menos");
            }
            verTudoExpandido = !verTudoExpandido;
        });

        btnSeguirLoja.setOnClickListener(view -> {

            if (anuncio == null) return;

            String vendedorId = anuncio.getIdVendedor();
            if (vendedorId == null) return;

            //btnSeguirLoja.setEnabled(false);

            boolean novoEstado = !estaSeguindo;
            atualizarBotaoSeguir(novoEstado);

            if (estaSeguindo) {
                usuarioLogado.deixarDeSeguirLoja(vendedorId);
            } else {
                usuarioLogado.seguirLoja(vendedorId);
            }

        });
    }

    private void atualizarBotaoSeguir(boolean seguindo) {
        this.estaSeguindo = seguindo;

        if (seguindo) {

            soundPool.play(somSino, 1, 1, 0, 0, 1);
            txtBell.animate()
                    .scaleX(0.85f)
                    .scaleY(0.85f)
                    .setDuration(80)
                    .withEndAction(() -> {

                        // 🔄 Atualiza estado AQUI (somente aqui)
                        btnSeguirLoja.setTextColor(ContextCompat.getColor(this, R.color.dourado));
                        btnSeguirLoja.setText("Inscrito ");
                        txtBell.setCompoundDrawablesWithIntrinsicBounds(
                                null,
                                null,
                                ContextCompat.getDrawable(this, R.drawable.icons8_notification_13_gold),
                                null
                        );

                        // 🔙 Bounce
                        txtBell.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(200)
                                .setInterpolator(new android.view.animation.OvershootInterpolator())
                                .start();

                        // 🔔 Balanço do sino
                        txtBell.animate()
                                .rotation(15f)
                                .setDuration(100)
                                .withEndAction(() ->
                                        txtBell.animate()
                                                .rotation(-10f)
                                                .setDuration(100)
                                                .withEndAction(() ->
                                                        txtBell.animate()
                                                                .rotation(5f)
                                                                .setDuration(100)
                                                                .withEndAction(() ->
                                                                        txtBell.animate()
                                                                                .rotation(0f)
                                                                                .setDuration(100)
                                                                                .start()
                                                                ).start()
                                                ).start()
                                ).start();

                    }).start();

        } else {

            // Sem animação (ou pode animar também se quiser)
            btnSeguirLoja.setText("Inscreva-se ");
            btnSeguirLoja.setTextColor(ContextCompat.getColor(this, R.color.white));
            txtBell.setCompoundDrawablesWithIntrinsicBounds(
                    null,
                    null,
                    null,
                    null
            );
        }
    }


    private void adicionandoProdutoNoCarrinho() {
        AnuncioMeuCarrinhoModel item = new AnuncioMeuCarrinhoModel();

        item.setIdAnuncio(anuncio.getIdAnuncio());
        item.setTitulo(anuncio.getTitulo());
        item.setValorString(anuncio.getValorString());
        item.setValorCentavos(anuncio.getValorCentavos());
        item.setCheckedCarrinho(true);

        if (anuncio.getFotos() != null && !anuncio.getFotos().isEmpty()) {
            item.setUrlImage(anuncio.getFotos().get(0));
        }

        item.setEstado(anuncio.getEstado());
        item.setCategoria(anuncio.getCategoria());
        item.setTotalItem(1);
        item.setContrato("Contrato1");

        // FECHA O DIALOG SOMENTE QUANDO O FIREBASE TERMINAR
        item.salvar();
    }

    private void recuperandoInformaesAnuncio() {
        anuncioRef = ConfiguracaoFirebase.getFirebaseDatabase().child("anuncios")
                .child(anuncio.getEstado())
                .child(anuncio.getCategoria())
                .child(anuncio.getIdAnuncio());

        anuncioRef.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                AnuncioModel anuncio = snapshot.getValue(AnuncioModel.class);

                if (anuncio == null) return;

                // Nome e preço (caso queira garantir)
                txtNomeProduto.setText(anuncio.getTitulo());
                txtPrecoVisualizacao.setText(String.valueOf(anuncio.getValorString()));
                txtDescricaoProduto.setText(String.valueOf(anuncio.getDescricao()));
                //textEndereçoEntrega.setText(String.valueOf(usuario.getEnderecoPadrao()));


                if (anuncio.getVendidos() == 0) cardViewFeedBack.setVisibility(GONE);
                txtVendidos.setText(String.valueOf(anuncio.getVendidos()));

                txtAvaliacao.setVisibility(VISIBLE);
                txtAvaliacao.setText(Double.toString(anuncio.getAvaliacao()));
                if (anuncio.getAvaliacao() < 2.4) txtAvaliacao.setVisibility(GONE);


                // SLIDER DE IMAGENS
                imageList.clear();

                if (anuncio.getFotos() != null) {
                    for (String url : anuncio.getFotos()) {
                        imageList.add(new SlideModel(url, ScaleTypes.FIT));
                    }
                }

                ImageSlider imageSlider = findViewById(R.id.sliderProdutos);
                imageSlider.setImageList(imageList);
                //imageSlider.setsceType;
            }


            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        if (usuarioLogado != null && usuarioLogado.getEnderecoPadrao() != null) {
            textEndereçoEntrega.setText(usuarioLogado.getEnderecoPadrao());
        }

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
        Intent intent = new Intent(getApplicationContext(), MeuCarrinhoActivity.class);
        startActivity(intent);
    }

    private void configuracao_navegationbar_statusbar() {
        setSupportActionBar(toolbar);

        // Configura a cor da Status Bar e Navigation Bar para versões antigas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.azul2));
            window.setNavigationBarColor(ContextCompat.getColor(this, R.color.cinza_nav_bar));
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
    private void inicializar() {

        btnChat = findViewById(R.id.btnChat);
        btnCompra = findViewById(R.id.btnCompra);
        toolbar = findViewById(R.id.toolbar7);
        btnAddCarrinho = findViewById(R.id.btnAddCarrinho);
        txtNomeProduto = findViewById(R.id.txtNomeProdutoVisualizacao);
        textEndereçoEntrega = findViewById(R.id.textEndereçoEntrega);
        txtAvaliacao = findViewById(R.id.txtAvaliacao);
        txtVendidos = findViewById(R.id.txtVendidos);
        txtVerTudoFeedBack = findViewById(R.id.txtVerTudoFeedBack);
        txtPrecoVisualizacao = findViewById(R.id.txtPrecoVisualizacao);
        txtDescricaoProduto = findViewById(R.id.txtDescricaoProduto);
        btnSeguirLoja = findViewById(R.id.btnSeguirLoja);
        cardViewFeedBack = findViewById(R.id.cardViewFeedBack);
        txtVerTudoDescricao = findViewById(R.id.txtVerTudoDescricao);
        constraintLayoutDescricao = findViewById(R.id.constraintLayoutDescricao);
        txtBell = findViewById(R.id.txtBell);

        recyclerViewComentarios = findViewById(R.id.recyclerViewComentarios);
        recyclerViewprodutosMesmaLoja = findViewById(R.id.recyclerViewprodutosMesmaLoja);
        recyclerViewProdutosSemelhantes = findViewById(R.id.recyclerViewProdutosSemelhantes);

        mainLayout = findViewById(R.id.main_chat);

    }

}