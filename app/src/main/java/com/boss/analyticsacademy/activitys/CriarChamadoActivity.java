package com.boss.analyticsacademy.activitys;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.model.ChamadoModel;
import com.boss.analyticsacademy.session.UsuarioSession;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Objects;

public class CriarChamadoActivity extends AppCompatActivity {

    private TextInputEditText editAssuntoChamado;
    private TextInputEditText editDescricaoChamado;
    private Spinner spinnerClassificacao;
    private Button buttonEnviarChamado;
    private Toolbar toolbar;

    private FirebaseAuth auth;
    private DatabaseReference firebaseRef;
    private String idUsuarioLogado;
    private View mainLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_criar_chamado);

        inicializarComponentes();
        configurarToolbar();
        configurarJanela();
        inicializarFirebase();
        configurarSpinnerClassificacao();
        configurarBotaoEnviar();
    }



    private void inicializarComponentes() {
        editAssuntoChamado = findViewById(R.id.edit_assunto_chamado);
        editDescricaoChamado = findViewById(R.id.edit_descricao_chamado);
        spinnerClassificacao = findViewById(R.id.spinner_classificacao);
        buttonEnviarChamado = findViewById(R.id.button_enviar_chamado);
        toolbar = findViewById(R.id.toolbar);
        mainLayout = findViewById(R.id.main_chat);
    }
    private void configurarJanela() {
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
    private void configurarToolbar() {
        toolbar.setTitle("Abrir Novo Chamado");

        // Configura a cor da Status Bar e Navigation Bar para versões antigas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.azul));
            window.setNavigationBarColor(ContextCompat.getColor(this, R.color.gray));
        }

        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
    }

    private void inicializarFirebase() {
        auth = FirebaseAuth.getInstance();
        firebaseRef = FirebaseDatabase.getInstance().getReference();
        if (UsuarioSession.getUsuario() != null) {
            idUsuarioLogado = UsuarioSession.getUsuario().getIdUsuario();
        } else if (auth.getCurrentUser() != null) {
            idUsuarioLogado = auth.getCurrentUser().getUid();
        } else {
            Toast.makeText(this, "Usuário não logado. Por favor, faça login.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void configurarSpinnerClassificacao() {
        String[] classificacoes = {"Pagamentos", "Entregas", "Minha Conta", "Problemas com Vendedor", "Problemas Técnicos", "Sugestões", "Outros"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classificacoes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerClassificacao.setAdapter(adapter);
    }

    private void configurarBotaoEnviar() {
        buttonEnviarChamado.setOnClickListener(v -> {
            if (idUsuarioLogado == null) {
                Toast.makeText(this, "Você precisa estar logado para abrir um chamado.", Toast.LENGTH_SHORT).show();
                return;
            }
            criarNovoChamado();
        });
    }

    private void criarNovoChamado() {
        String assunto = Objects.requireNonNull(editAssuntoChamado.getText()).toString().trim();
        String descricao = Objects.requireNonNull(editDescricaoChamado.getText()).toString().trim();
        String classificacao = spinnerClassificacao.getSelectedItem().toString();

        if (assunto.isEmpty()) {
            editAssuntoChamado.setError("O assunto é obrigatório.");
            editAssuntoChamado.requestFocus();
            return;
        }
        if (descricao.isEmpty()) {
            editDescricaoChamado.setError("A descrição é obrigatória.");
            editDescricaoChamado.requestFocus();
            return;
        }

        String idChamado = firebaseRef.child("chamados").child(idUsuarioLogado).push().getKey();
        long dataCriacao = System.currentTimeMillis();
        String status = "Aberto";

        ChamadoModel novoChamado = new ChamadoModel(idChamado, idUsuarioLogado, assunto, descricao, status, dataCriacao, classificacao);

        if (idChamado != null) {
            firebaseRef.child("chamados").child(idUsuarioLogado).child(idChamado).setValue(novoChamado)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(CriarChamadoActivity.this, "Chamado aberto com sucesso!", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(CriarChamadoActivity.this, "Erro ao abrir chamado: " + Objects.requireNonNull(task.getException()).getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}