package com.boss.analyticsacademy.activitys;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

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
import com.boss.analyticsacademy.adapter.AdapterProdutos;
import com.boss.analyticsacademy.adapter.GridSpacingItemDecoration;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.historico.HistoricoManager;
import com.boss.analyticsacademy.model.AnuncioModel;
import com.boss.analyticsacademy.model.HistoricoEvent;
import com.boss.analyticsacademy.session.UsuarioSession;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class HistoricoActivity extends AppCompatActivity {

    private RecyclerView recyclerHistorico;
    private AdapterProdutos adapterAnuncios;
    private AdapterProdutos adapterHistorico;
    private List<HistoricoEvent> listaHistorico = new ArrayList<>();
    private List<AnuncioModel> listaAnuncios = new ArrayList<>();
    private ProgressBar progressBar;
    private TextView textNenhumHistorico;
    private Toolbar toolbar;
    private View mainLayout;

    private FirebaseAuth auth;
    private DatabaseReference firebaseRef, historicoRef, anuncioRef;
    private String idUsuarioLogado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historico);

        inicializarComponentes();
        configurarToolbar();
        configurandoJanela();
        inicializarFirebase();
//        configurarRecyclerView();
        //        carregarHistorico();
        configurandoRecyclerAnuncios();
    }

    private void inicializarComponentes() {
        mainLayout = findViewById(R.id.main_historico);
        recyclerHistorico = findViewById(R.id.recyclerHistorico);
        progressBar = findViewById(R.id.progressBarHistorico);
        textNenhumHistorico = findViewById(R.id.text_nenhum_historico);
        toolbar = findViewById(R.id.toolbar);
    }

    private void configurarToolbar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.azul2));
            window.setNavigationBarColor(ContextCompat.getColor(this, R.color.cinza_nav_bar));
        }

        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
    }

    private void configurandoJanela() {
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout, (v, insets) -> {
            Insets systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            toolbar.setPadding(
                    toolbar.getPaddingLeft(),
                    systemBarsInsets.top,
                    toolbar.getPaddingRight(),
                    toolbar.getPaddingBottom()
            );

            recyclerHistorico.setPadding(
                    recyclerHistorico.getPaddingLeft(),
                    recyclerHistorico.getPaddingTop(),
                    recyclerHistorico.getPaddingRight(),
                    systemBarsInsets.bottom
            );

            return insets;
        });
    }

    private void inicializarFirebase() {
        auth = FirebaseAuth.getInstance();
        firebaseRef = FirebaseDatabase.getInstance().getReference();
        if (UsuarioSession.getUsuario() != null) {
            idUsuarioLogado = UsuarioSession.getUsuario().getIdUsuario();
        } else if (auth.getCurrentUser() != null) {
            idUsuarioLogado = auth.getCurrentUser().getUid();
        } else {
            Toast.makeText(this, "Usuário não logado.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

//    private void configurarRecyclerView() {
//        recyclerHistorico.setLayoutManager(new LinearLayoutManager(this));
//        adapterHistorico = new AdapterProdutos(listaAnuncios, this);
//        recyclerHistorico.setAdapter(adapterHistorico);
//        recyclerHistorico.setHasFixedSize(true);
//    }

    private void configurandoRecyclerAnuncios() {


        RecyclerView.LayoutManager layoutManager = new GridLayoutManager(getApplicationContext(), 2);
        int spacingInPixels = getResources().getDimensionPixelSize(R .dimen.spacing_16);

        if (recyclerHistorico.getItemDecorationCount() == 0) {
            recyclerHistorico.addItemDecoration(
                    new GridSpacingItemDecoration(2, spacingInPixels, true)
            );
        }

        recyclerHistorico.setItemViewCacheSize(20);

        recyclerHistorico.setLayoutManager(layoutManager);
        recyclerHistorico.setHasFixedSize(true);

        ArrayList<String> cuponsList = new ArrayList<>(Arrays.asList("10", "15"));
        adapterAnuncios = new AdapterProdutos(listaAnuncios, this, cuponsList);

        recyclerHistorico.setAdapter(adapterAnuncios);

        recuperarProdutosFirebase();
    }

    private void recuperarProdutosFirebase() {

        progressBar.setVisibility(View.VISIBLE);

        historicoRef = ConfiguracaoFirebase
                .getFirebaseDatabase()
                .child("historicos")
                .child("comprador")
                .child(idUsuarioLogado);

        anuncioRef = ConfiguracaoFirebase
                .getFirebaseDatabase()
                .child("anuncios_detalhe");

        historicoRef.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                listaHistorico.clear();
                listaAnuncios.clear();

                if (!snapshot.exists()) {

                    progressBar.setVisibility(View.GONE);
                    textNenhumHistorico.setVisibility(View.VISIBLE);
                    return;
                }

                List<String> idsAnuncios = new ArrayList<>();

                // =========================
                // HISTÓRICO
                // =========================
                for (DataSnapshot ds : snapshot.getChildren()) {

                    HistoricoEvent evento = ds.getValue(HistoricoEvent.class);

                    if (evento == null)
                        continue;

                    // Apenas anúncios visualizados
                    if (!"ANUNCIO_VISUALIZADO".equals(evento.getTipoEvento()))
                        continue;

                    // ID anúncio
                    String idAnuncio = evento.getReferenciaId();

                    if (idAnuncio == null || idAnuncio.isEmpty())
                        continue;

                    // Evita duplicados
                    if (!idsAnuncios.contains(idAnuncio)) {

                        idsAnuncios.add(idAnuncio);
                    }
                }

                // Ordem mais recente primeiro
                Collections.reverse(idsAnuncios);

                if (idsAnuncios.isEmpty()) {

                    progressBar.setVisibility(View.GONE);
                    textNenhumHistorico.setVisibility(View.VISIBLE);
                    return;
                }

                final int total = idsAnuncios.size();
                final int[] carregados = {0};

                // =========================
                // BUSCAR ANÚNCIOS
                // =========================
                for (String idAnuncio : idsAnuncios) {

                    anuncioRef.child(idAnuncio)
                            .addListenerForSingleValueEvent(new ValueEventListener() {

                                @Override
                                public void onDataChange(@NonNull DataSnapshot snapshot) {

                                    if (snapshot.exists()) {

                                        AnuncioModel anuncio =
                                                snapshot.getValue(AnuncioModel.class);

                                        if (anuncio != null) {

                                            listaAnuncios.add(anuncio);
                                        }
                                    }

                                    carregados[0]++;

                                    finalizarCarregamento(total, carregados[0]);
                                }

                                @Override
                                public void onCancelled(@NonNull DatabaseError error) {

                                    carregados[0]++;

                                    finalizarCarregamento(total, carregados[0]);
                                }
                            });
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

                progressBar.setVisibility(View.GONE);

                Toast.makeText(
                        HistoricoActivity.this,
                        error.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void finalizarCarregamento(int total, int carregados) {

        if (carregados == total) {

            progressBar.setVisibility(View.GONE);

            if (listaAnuncios.isEmpty()) {

                textNenhumHistorico.setVisibility(View.VISIBLE);

            } else {

                textNenhumHistorico.setVisibility(View.GONE);
            }

            adapterAnuncios.notifyDataSetChanged();
        }
    }

//    private void carregarHistorico() {
//        progressBar.setVisibility(View.VISIBLE);
//        textNenhumHistorico.setVisibility(View.GONE);
//        listaHistorico.clear();
//
//        if (idUsuarioLogado == null) {
//            progressBar.setVisibility(View.GONE);
//            textNenhumHistorico.setVisibility(View.VISIBLE);
//            return;
//        }
//
//        // Referência: historicos > comprador > idUsuario
//        DatabaseReference historicoRef = firebaseRef.child("historicos")
//                .child("comprador")
//                .child(idUsuarioLogado);
//
//        historicoRef.addListenerForSingleValueEvent(new ValueEventListener() {
//            @Override
//            public void onDataChange(@NonNull DataSnapshot snapshot) {
//                if (snapshot.exists()) {
//                    List<String> idsAnunciosParaBuscar = new ArrayList<>();
//                    for (DataSnapshot ds : snapshot.getChildren()) {
//                        // Verificamos se o tipoEvento é ANUNCIO_VISUALIZADO
//                        String tipoEvento = ds.child("tipoEvento").getValue(String.class);
//                        if ("ANUNCIO_VISUALIZADO".equals(tipoEvento)) {
//                            // A chave do nó é o idAnuncio ou está dentro de referenciaId
//                            String idAnuncio = ds.child("referenciaId").getValue(String.class);
//                            if (idAnuncio != null && !idsAnunciosParaBuscar.contains(idAnuncio)) {
//                                idsAnunciosParaBuscar.add(idAnuncio);
//                            }
//                        }
//                    }
//                    buscarDetalhesAnuncios(idsAnunciosParaBuscar);
//                } else {
//                    progressBar.setVisibility(View.GONE);
//                    textNenhumHistorico.setVisibility(View.VISIBLE);
//                    adapterHistorico.notifyDataSetChanged();
//                }
//            }
//
//            @Override
//            public void onCancelled(@NonNull DatabaseError error) {
//                progressBar.setVisibility(View.GONE);
//                Toast.makeText(HistoricoActivity.this, "Erro ao carregar histórico: " + error.getMessage(), Toast.LENGTH_SHORT).show();
//            }
//        });
//    }

//    private void buscarDetalhesAnuncios(List<String> idsAnuncios) {
//        if (idsAnuncios.isEmpty()) {
//            progressBar.setVisibility(View.GONE);
//            textNenhumHistorico.setVisibility(View.VISIBLE);
//            adapterHistorico.notifyDataSetChanged();
//            return;
//        }
//
//        final int[] count = {0};
//        for (String idAnuncio : idsAnuncios) {
//            // Buscando no nó anuncios_detalhe conforme solicitado
//            firebaseRef.child("anuncios_detalhe").child(idAnuncio).addListenerForSingleValueEvent(new ValueEventListener() {
//                @Override
//                public void onDataChange(@NonNull DataSnapshot snapshot) {
//                    if (snapshot.exists()) {
//                        AnuncioModel anuncio = snapshot.getValue(AnuncioModel.class);
//                        if (anuncio != null) {
//                            listaHistorico.add(anuncio);
//                        }
//                    }
//                    count[0]++;
//                    if (count[0] == idsAnuncios.size()) {
//                        progressBar.setVisibility(View.GONE);
//                        if (listaHistorico.isEmpty()) {
//                            textNenhumHistorico.setVisibility(View.VISIBLE);
//                        }
//                        adapterHistorico.notifyDataSetChanged();
//                    }
//                }
//
//                @Override
//                public void onCancelled(@NonNull DatabaseError error) {
//                    count[0]++;
//                    if (count[0] == idsAnuncios.size()) {
//                        progressBar.setVisibility(View.GONE);
//                        if (listaHistorico.isEmpty()) {
//                            textNenhumHistorico.setVisibility(View.VISIBLE);
//                        }
//                        adapterHistorico.notifyDataSetChanged();
//                    }
//                }
//            });
//        }
//    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}