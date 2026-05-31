package com.boss.analyticsacademy.activitys;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterChamados;
import com.boss.analyticsacademy.adapter.AdapterFAQ;
import com.boss.analyticsacademy.model.ChamadoModel;
import com.boss.analyticsacademy.model.FAQModel;
import com.boss.analyticsacademy.session.UsuarioSession;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AjudaSuporteActivity extends AppCompatActivity {

    private TextView textSaudacao;
    private RecyclerView recyclerViewFAQ;
    private RecyclerView recyclerViewChamados;
    private Button buttonAbrirChamado;
    private Button buttonWhatsapp;
    private Button buttonEmail;
    private Toolbar toolbar;

    private AdapterFAQ adapterFAQ;
    private List<FAQModel> faqList = new ArrayList<>();

    private AdapterChamados adapterChamados;
    private List<ChamadoModel> chamadosList = new ArrayList<>();

    private FirebaseAuth auth;
    private DatabaseReference firebaseRef;
    private String idUsuarioLogado;
    private View mainLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajuda_suporte);

        inicializarComponentes();
        configurarToolbar();
        configurarJanela();
        inicializarFirebase();
        configurarSaudacao();
        popularFAQ();
        configurarRecyclerViewFAQ();
        configurarRecyclerViewChamados();
        carregarChamados();
        configurarBotoesContato();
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

    private void inicializarComponentes() {
        textSaudacao = findViewById(R.id.text_saudacao);
        recyclerViewFAQ = findViewById(R.id.recyclerViewFAQ);
        recyclerViewChamados = findViewById(R.id.recyclerViewChamados);
        buttonAbrirChamado = findViewById(R.id.button_abrir_chamado);
        buttonWhatsapp = findViewById(R.id.button_whatsapp);
        buttonEmail = findViewById(R.id.button_email);
        toolbar = findViewById(R.id.toolbar);
        mainLayout = findViewById(R.id.main_chat);
    }

    private void configurarToolbar() {
        toolbar.setTitle("Ajuda e Suporte");

        // Configura a cor da Status Bar e Navigation Bar para versões antigas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.azul2));
            window.setNavigationBarColor(ContextCompat.getColor(this, R.color.cinza_nav_bar));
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
            // Usuário não logado, pode ser necessário redirecionar ou mostrar mensagem
            idUsuarioLogado = null;
        }
    }

    private void configurarSaudacao() {
        String nomeUsuario = "";
        if (UsuarioSession.getUsuario() != null) {
            nomeUsuario = UsuarioSession.getUsuario().getNome();
        } else if (auth.getCurrentUser() != null && auth.getCurrentUser().getDisplayName() != null) {
            nomeUsuario = auth.getCurrentUser().getDisplayName();
        }

        if (!nomeUsuario.isEmpty()) {
            textSaudacao.setText("Olá " + nomeUsuario + ", como podemos te ajudar?");
        } else {
            textSaudacao.setText("Olá, como podemos te ajudar?");
        }
    }

    private void popularFAQ() {
        faqList.add(new FAQModel("Como faço para comprar um produto?", "Para comprar, navegue pelos produtos, adicione ao carrinho e finalize a compra seguindo os passos de pagamento."));
        faqList.add(new FAQModel("Quais são as formas de pagamento aceitas?", "Aceitamos cartões de crédito (Visa, MasterCard, Elo), boleto bancário e PIX."));
        faqList.add(new FAQModel("Como acompanho meu pedido?", "Você pode acompanhar o status do seu pedido na seção 'Meus Pedidos' no seu perfil."));
        faqList.add(new FAQModel("Posso cancelar um pedido?", "O cancelamento é possível antes do envio. Entre em contato com o suporte para verificar a possibilidade."));
        faqList.add(new FAQModel("Como entro em contato com o vendedor?", "Na página do produto, você encontrará um botão para 'Falar com o Vendedor'."));
        faqList.add(new FAQModel("Esqueci minha senha, o que fazer?", "Na tela de login, clique em 'Esqueci minha senha' e siga as instruções para redefinir."));
        faqList.add(new FAQModel("Como faço para vender no marketplace?", "Para se tornar um vendedor, acesse a seção 'Vender' no menu principal e siga o processo de cadastro."));
        faqList.add(new FAQModel("Qual o prazo de entrega?", "O prazo de entrega varia de acordo com o produto e a sua localização. Você pode verificar o prazo estimado na página do produto."));
        faqList.add(new FAQModel("Como funciona a política de devolução?", "Nossa política de devolução permite a troca ou reembolso em até 7 dias após o recebimento, conforme as condições especificadas em 'Termos e Condições'."));
        faqList.add(new FAQModel("Tenho um problema técnico com o aplicativo.", "Por favor, abra um chamado detalhando o problema, incluindo prints de tela se possível, para que nossa equipe técnica possa ajudar."));
    }

    private void configurarRecyclerViewFAQ() {
        recyclerViewFAQ.setLayoutManager(new LinearLayoutManager(this));
        adapterFAQ = new AdapterFAQ(faqList);
        recyclerViewFAQ.setAdapter(adapterFAQ);
    }

    private void configurarRecyclerViewChamados() {
        recyclerViewChamados.setLayoutManager(new LinearLayoutManager(this));
        adapterChamados = new AdapterChamados(chamadosList);
        recyclerViewChamados.setAdapter(adapterChamados);
    }

    private void carregarChamados() {
        if (idUsuarioLogado == null) {
            Toast.makeText(this, "Faça login para ver seus chamados.", Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseReference chamadosUsuarioRef = firebaseRef.child("chamados").child(idUsuarioLogado);
        chamadosUsuarioRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                chamadosList.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    ChamadoModel chamado = ds.getValue(ChamadoModel.class);
                    if (chamado != null) {
                        chamadosList.add(chamado);
                    }
                }
                adapterChamados.notifyDataSetChanged();
                if (chamadosList.isEmpty()) {
                    // Opcional: mostrar uma mensagem de "Nenhum chamado aberto"
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AjudaSuporteActivity.this, "Erro ao carregar chamados: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurarBotoesContato() {
        buttonAbrirChamado.setOnClickListener(v -> {
            if (idUsuarioLogado == null) {
                Toast.makeText(this, "Faça login para abrir um chamado.", Toast.LENGTH_SHORT).show();
                return;
            }

            // iniciar uma nova activity:
             Intent intent = new Intent(this, CriarChamadoActivity.class);
             startActivity(intent);
        });

        buttonWhatsapp.setOnClickListener(v -> {
            String phoneNumber = "+5511999999999"; // Substitua pelo número de WhatsApp
            String message = "Olá, preciso de suporte com o aplicativo.";
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("https://api.whatsapp.com/send?phone=" + phoneNumber + "&text=" + message));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(this, "WhatsApp não instalado.", Toast.LENGTH_SHORT).show();
            }
        });

        buttonEmail.setOnClickListener(v -> {
            String[] recipients = {"suporte@seumarketplace.com.br"}; // Substitua pelo seu e-mail de suporte
            String subject = "Suporte - Marketplace";
            String body = "Olá, \n\n";

            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:")); // Only email apps should handle this
            intent.putExtra(Intent.EXTRA_EMAIL, recipients);
            intent.putExtra(Intent.EXTRA_SUBJECT, subject);
            intent.putExtra(Intent.EXTRA_TEXT, body);

            try {
                startActivity(Intent.createChooser(intent, "Enviar e-mail via..."));
            } catch (android.content.ActivityNotFoundException ex) {
                Toast.makeText(this, "Não há aplicativos de e-mail instalados.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}