package com.boss.analyticsacademy.activitys;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterFavoritos;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.AnuncioModel;
import com.boss.analyticsacademy.session.UsuarioSession;
import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MeusFavoritadosActivity extends AppCompatActivity {

    private RecyclerView recyclerViewFavoritos;
    private AdapterFavoritos adapterFavoritos;
    private List<AnuncioModel> anunciosFavoritados = new ArrayList<>();
    private ProgressBar progressBar;
    private TextView textNenhumFavorito;
    private Toolbar toolbar;
    private View mainLayout;

    private FirebaseAuth auth;
    private DatabaseReference firebaseRef;
    private String idUsuarioLogado;

    private boolean modoEdicaoAtivado = false;
    private MenuItem menuEditar;
    private MenuItem menuRemover;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meus_favoritados);

        inicializarComponentes();
        configurarToolbar();
        inicializarFirebase();
        configurarRecyclerView();
        carregarAnunciosFavoritados();


        configurandoJanela();


    }

    private void configurandoJanela() {
        // Correção para o erro de compilação: usando androidx.core.graphics.Insets corretamente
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
            recyclerViewFavoritos.setPadding(
                    recyclerViewFavoritos.getPaddingLeft(),
                    recyclerViewFavoritos.getPaddingTop(),
                    recyclerViewFavoritos.getPaddingRight(),
                    systemBarsInsets.bottom
            );

            return insets;
        });
    }

    private void inicializarComponentes() {
        mainLayout = findViewById(R.id.main_chat);
        recyclerViewFavoritos = findViewById(R.id.recyclerViewFavoritos);
        progressBar = findViewById(R.id.progressBar);
        textNenhumFavorito = findViewById(R.id.text_nenhum_favorito);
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

        toolbar.setTitle("Meus Favoritos");
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_editar_favoritos) {
            alternarModoEdicao();
            return true;
        } else if (id == R.id.menu_remover_favoritos) {
            removerAnunciosSelecionados();
            return true;
        } else if (id == android.R.id.home) {
            if (modoEdicaoAtivado) {
                alternarModoEdicao();
            } else {
                finish();
            }
            return true;
        }

        return super.onOptionsItemSelected(item);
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

    private void configurarRecyclerView() {
        recyclerViewFavoritos.setLayoutManager(new LinearLayoutManager(this));
        adapterFavoritos = new AdapterFavoritos(anunciosFavoritados, this);
        recyclerViewFavoritos.setAdapter(adapterFavoritos);
        recyclerViewFavoritos.setHasFixedSize(true);
    }

    private void carregarAnunciosFavoritados() {
        progressBar.setVisibility(View.VISIBLE);
        textNenhumFavorito.setVisibility(View.GONE);
        anunciosFavoritados.clear();

        if (idUsuarioLogado == null) {
            progressBar.setVisibility(View.GONE);
            textNenhumFavorito.setVisibility(View.VISIBLE);
            return;
        }

        DatabaseReference favoritosRef = firebaseRef.child("meus_favoritados").child(idUsuarioLogado);
        favoritosRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    List<String> idsAnunciosFavoritados = new ArrayList<>();
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        idsAnunciosFavoritados.add(ds.getKey());
                    }
                    buscarDetalhesAnuncios(idsAnunciosFavoritados);
                } else {
                    progressBar.setVisibility(View.GONE);
                    textNenhumFavorito.setVisibility(View.VISIBLE);
                    adapterFavoritos.notifyDataSetChanged();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MeusFavoritadosActivity.this, "Erro ao carregar favoritos: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void buscarDetalhesAnuncios(List<String> idsAnuncios) {
        if (idsAnuncios.isEmpty()) {
            progressBar.setVisibility(View.GONE);
            textNenhumFavorito.setVisibility(View.VISIBLE);
            adapterFavoritos.notifyDataSetChanged();
            return;
        }

        final int[] count = {0};
        for (String idAnuncio : idsAnuncios) {
            firebaseRef.child("anuncios_detalhe").child(idAnuncio).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        AnuncioModel anuncio = snapshot.getValue(AnuncioModel.class);
                        if (anuncio != null) {
                            anunciosFavoritados.add(anuncio);
                        }
                    }
                    count[0]++;
                    if (count[0] == idsAnuncios.size()) {
                        progressBar.setVisibility(View.GONE);
                        if (anunciosFavoritados.isEmpty()) {
                            textNenhumFavorito.setVisibility(View.VISIBLE);
                        }
                        adapterFavoritos.notifyDataSetChanged();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    count[0]++;
                    if (count[0] == idsAnuncios.size()) {
                        progressBar.setVisibility(View.GONE);
                        if (anunciosFavoritados.isEmpty()) {
                            textNenhumFavorito.setVisibility(View.VISIBLE);
                        }
                        adapterFavoritos.notifyDataSetChanged();
                    }
                    Toast.makeText(MeusFavoritadosActivity.this, "Erro ao buscar detalhes do anúncio: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_favoritos, menu);
        menuEditar = menu.findItem(R.id.menu_editar_favoritos);
        menuRemover = menu.findItem(R.id.menu_remover_favoritos);
        atualizarVisibilidadeMenus();
        return true;
    }



    private void alternarModoEdicao() {
        modoEdicaoAtivado = !modoEdicaoAtivado;
        adapterFavoritos.setModoEdicaoAtivado(modoEdicaoAtivado);
        adapterFavoritos.getSelecionadosParaRemocao().clear();
        atualizarVisibilidadeMenus();
    }

    private void atualizarVisibilidadeMenus() {
        if (menuEditar != null && menuRemover != null) {
            if (modoEdicaoAtivado) {
                menuEditar.setTitle("Concluir");
                menuRemover.setVisible(true);
            } else {
                menuEditar.setTitle("Editar");
                menuRemover.setVisible(false);
            }
        }
    }

    private void removerAnunciosSelecionados() {
        if (adapterFavoritos.getSelecionadosParaRemocao().isEmpty()) {
            Toast.makeText(this, "Selecione ao menos um anúncio para remover.", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        final int[] countRemovidos = {0};
        List<AnuncioModel> paraRemover = new ArrayList<>(adapterFavoritos.getSelecionadosParaRemocao());

        for (AnuncioModel anuncio : paraRemover) {
            firebaseRef.child("meus_favoritados").child(idUsuarioLogado).child(anuncio.getIdAnuncio()).removeValue()
                    .addOnCompleteListener(task -> {
                        countRemovidos[0]++;
                        if (countRemovidos[0] == paraRemover.size()) {
                            Toast.makeText(MeusFavoritadosActivity.this, "Anúncios removidos com sucesso!", Toast.LENGTH_SHORT).show();
                            adapterFavoritos.removerSelecionados();
                            alternarModoEdicao();
                            progressBar.setVisibility(View.GONE);
                            if (anunciosFavoritados.isEmpty()) {
                                textNenhumFavorito.setVisibility(View.VISIBLE);
                            }
                        }
                    });
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (modoEdicaoAtivado) {
            alternarModoEdicao();
            return true;
        }
        return super.onSupportNavigateUp();
    }
}