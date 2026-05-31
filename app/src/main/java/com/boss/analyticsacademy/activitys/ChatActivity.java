package com.boss.analyticsacademy.activitys;

import static android.view.View.INVISIBLE;

import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterChat;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.AnuncioModel;
import com.boss.analyticsacademy.model.ConversationModel;
import com.boss.analyticsacademy.model.MensagemModel;
import com.boss.analyticsacademy.model.UsuarioModel;
import com.boss.analyticsacademy.utils.AdapterChatUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.ServerValue;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import de.hdodenhof.circleimageview.CircleImageView;

public class ChatActivity extends AppCompatActivity {
    private UsuarioModel dialogante;
    private TextView textNomeChat, nome_loja, nome_produto, preco_produto, n_vendas;
    private CircleImageView foto;
    private EditText MensagemChat;
    private String conversationId;
    private String usuarioLogadoId;
    private String productId; // Adicionado para o novo conversationId
    private boolean isSending = false;
    private RecyclerView recyclerViewChat;
    private AdapterChat adapterChat;
    private List<MensagemModel> listaMensagens = new ArrayList<>();
    private List<MensagemModel> listaComSeparadores = new ArrayList<>();
    private FloatingActionButton btnVoltar;
    private CircleImageView foto_chat;
    private ImageView foto_produto;
    private View mainLayout;
    private CardView cardView35;
    private ChildEventListener childEventListenerMensagens;
    private DatabaseReference mensagensRef;
    private UsuarioModel usuarioLogado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main_chat), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        inicializacao();

        configuracao_navegationbar_statusbar();

        recebendoInformacoes();

        ViewCompat.setOnApplyWindowInsetsListener(mainLayout, (v, insets) -> {
            Insets systemBarsInsets = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            cardView35.setPadding(
                    cardView35.getPaddingLeft(),
                    systemBarsInsets.top,
                    cardView35.getPaddingRight(),
                    cardView35.getPaddingBottom()
            );

            mainLayout.setPadding(
                    mainLayout.getPaddingLeft(),
                    mainLayout.getPaddingTop(),
                    mainLayout.getPaddingRight(),
                    systemBarsInsets.bottom
            );

            return insets;
        });

    }


    private void recebendoInformacoes() {

        dialogante = (UsuarioModel) getIntent().getSerializableExtra("conversar_com");
        productId = getIntent().getStringExtra("produto_id"); // Recupera o ID do produto

        if (dialogante == null || productId == null) { // Verifica se o produtoId também é nulo
            finish();
            return;
        }

        String posicao_dialogante = getIntent().getStringExtra("posicao_dialogante");

        textNomeChat.setText(dialogante.getNome());

        List<String> urlFotos = dialogante.getFotos();

        if (urlFotos != null && !urlFotos.isEmpty()) {
            Picasso.get()
                    .load(urlFotos.get(0))
                    .placeholder(R.drawable.ic_kabum)
                    .into(foto_chat);
        } else {
            foto_chat.setImageResource(R.drawable.ic_kabum);
        }

        if (posicao_dialogante.equals("vendedor")){
            nome_loja.setText(dialogante.getNome());
        } else {
            nome_loja.setText("");
        }

        recuperarProduto(productId);

        usuarioLogadoId = ConfiguracaoFirebase.getIdUsuario();

        recuperarUsuarioLogado(() -> {
            String conversaRecebida = getIntent().getStringExtra("conversationId");

            if (conversaRecebida != null) {
                conversationId = conversaRecebida;
                iniciarChat();

            } else {

                criarOuRecuperarConversation();
            }
        });
    }

    private void recuperarProduto(String produtoId) {

        if (produtoId == null) return;

        DatabaseReference ref = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("anuncios_detalhe")
                .child(produtoId);

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                AnuncioModel produto = snapshot.getValue(AnuncioModel.class);

                if (produto != null) {

                    nome_produto.setText(produto.getTitulo());

                    preco_produto.setText(produto.getValorString());

                    n_vendas.setText(produto.getVendidos() + " vendidos");

                    if (produto.getFotos() != null && !produto.getFotos().isEmpty()) {
                        Picasso.get()
                                .load(produto.getFotos().get(0))
                                .placeholder(R.drawable.user_padrao)
                                .into(foto_produto);
                    } else {
                        foto_produto.setImageResource(R.drawable.stand_image);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("CHAT", error.getMessage());
            }
        });
    }

    private void recuperarMensagens() {

        mensagensRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("messages")
                .child(conversationId);

        childEventListenerMensagens = mensagensRef
                .limitToLast(30)
                .addChildEventListener(new ChildEventListener() {

                    @Override
                    public void onChildAdded(@NonNull DataSnapshot snapshot,
                                             String previousChildName) {

                        MensagemModel mensagem = snapshot.getValue(MensagemModel.class);

                        if (mensagem != null) {

                            listaMensagens.add(mensagem);

                            Collections.sort(listaMensagens,
                                    (a, b) -> Long.compare(
                                            a.getCreatedAt(),
                                            b.getCreatedAt()
                                    ));

                            listaComSeparadores =
                                    AdapterChatUtils.adicionarSeparadores(listaMensagens);

//                            adapterChat.atualizarLista(listaComSeparadores);

                            recyclerViewChat.scrollToPosition(
                                    listaComSeparadores.size() - 1
                            );
                        }
                    }

                    @Override
                    public void onChildChanged(@NonNull DataSnapshot snapshot, String previousChildName) {

                    }
                    @Override
                    public void onChildRemoved(@NonNull DataSnapshot snapshot) {

                    }
                    @Override
                    public void onChildMoved(@NonNull DataSnapshot snapshot,String previousChildName) {

                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("CHAT", error.getMessage());
                    }
                });
    }

    private void configurarRecyclerView() {
        adapterChat = new AdapterChat(listaComSeparadores, usuarioLogadoId);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);

        recyclerViewChat.setLayoutManager(layoutManager);
        recyclerViewChat.setAdapter(adapterChat);
    }

    public void enviarMensagem(View view){
        salvarrMensagem();
    }

    private void salvarrMensagem() {

        if (conversationId == null) return;
        if (usuarioLogadoId == null) return;

        if (isSending) return;
        isSending = true;

        String texto = MensagemChat.getText().toString().trim();
        if (texto.isEmpty()) {
            isSending = false;
            return;
        }

        MensagemChat.setEnabled(false);

        DatabaseReference db = ConfiguracaoFirebase.getFirebaseDatabase();

        String messageId = db.child("messages")
                .child(conversationId)
                .push()
                .getKey();

        if (messageId == null) {
            MensagemChat.setEnabled(true);
            isSending = false;
            return;
        }

        MensagemModel mensagem = new MensagemModel();
        mensagem.setId(messageId);
        mensagem.setConversationId(conversationId);
        mensagem.setSenderId(usuarioLogadoId);
        mensagem.setText(texto);
        mensagem.setType("text");
        mensagem.setCreatedAt(System.currentTimeMillis());

        List<String> readBy = new ArrayList<>();
        readBy.add(usuarioLogadoId);
        mensagem.setReadBy(readBy);

        Map<String, Object> updates = new HashMap<>();
        updates.put("/messages/" + conversationId + "/" + messageId, mensagem);
        updates.put("/conversations/" + conversationId + "/lastMessage", texto);
        updates.put("/conversations/" + conversationId + "/lastMessageAt", System.currentTimeMillis());
        // Atualizar os nós de userConversations para ambos os participantes
        updates.put("/userConversations/" + usuarioLogadoId + "/" + conversationId, true);
        updates.put("/userConversations/" + dialogante.getIdUsuario() + "/" + conversationId, true);

        db.updateChildren(updates).addOnCompleteListener(task -> {

            isSending = false;
            MensagemChat.setEnabled(true);

            if (task.isSuccessful()) {
                MensagemChat.setText("");
            }
        });
    }



    private void iniciarChat() {
        configurarRecyclerView();
        recuperarMensagens();
    }

    private void criarOuRecuperarConversation() {

        DatabaseReference db = ConfiguracaoFirebase.getFirebaseDatabase();

        String userLogado = ConfiguracaoFirebase.getIdUsuario();
        String userDestino = dialogante.getIdUsuario();

        // Novo formato de conversationId: productId_buyerId_sellerId
        // É importante definir quem é o buyer e quem é o seller de forma consistente
        // Assumindo que o usuário logado pode ser o buyer ou o seller
        String buyerId = userLogado; // Exemplo: usuário logado é o comprador
        String sellerId = userDestino; // Exemplo: dialogante é o vendedor

        // Se o usuário logado for o vendedor e o dialogante o comprador, inverta
        // Isso depende da lógica de como a ChatActivity é iniciada
        // Por simplicidade, vamos assumir que dialogante é sempre o outro lado da conversa
        // e que o productId já foi passado.

        // Para garantir a unicidade e ordenação, podemos ordenar os IDs dos usuários
        String participant1 = userLogado;
        String participant2 = userDestino;
        if (participant1.compareTo(participant2) > 0) {
            String temp = participant1;
            participant1 = participant2;
            participant2 = temp;
        }

        conversationId = productId + "_" + participant1 + "_" + participant2;

        DatabaseReference conversationRef = db.child("conversations").child(conversationId);

        conversationRef.get().addOnSuccessListener(snapshot -> {

            if (!snapshot.exists()) {

                ConversationModel conversation = new ConversationModel();

                conversation.setId(conversationId);
                conversation.setProductId(productId);
                conversation.setBuyerId(userLogado); // Ajustar conforme a lógica real de quem é o comprador
                conversation.setSellerId(userDestino); // Ajustar conforme a lógica real de quem é o vendedor
                conversation.setLastMessage("");
                conversation.setLastMessageAt(0);
                conversation.setCreatedAt(System.currentTimeMillis());

                // Preencher os novos campos denormalizados
                conversation.setBuyerName(usuarioLogado.getNome());

                if (usuarioLogado.getFotos() != null && !usuarioLogado.getFotos().isEmpty()) {
                    conversation.setBuyerImageUrl(usuarioLogado.getFotos().get(0));
                }

                conversation.setSellerName(dialogante.getNome()); // Supondo que o dialogante é o vendedor
                if (dialogante.getFotos() != null && !dialogante.getFotos().isEmpty()) {
                    conversation.setSellerImageUrl(dialogante.getFotos().get(0));
                }

                // Recuperar informações do produto para denormalização
                DatabaseReference productRef = ConfiguracaoFirebase.getFirebaseDatabase().child("anuncios_detalhe").child(productId);
                productRef.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot productSnapshot) {
                        AnuncioModel anuncio = productSnapshot.getValue(AnuncioModel.class);
                        if (anuncio != null) {
                            conversation.setProductTitle(anuncio.getTitulo());
                            if (anuncio.getFotos() != null && !anuncio.getFotos().isEmpty()) {
                                conversation.setProductImageUrl(anuncio.getFotos().get(0));
                            }
                        }

                        Map<String, Boolean> participants = new HashMap<>();
                        participants.put(userLogado, true);
                        participants.put(userDestino, true);

                        conversation.setParticipants(participants);

                        Map<String, Object> updates = new HashMap<>();
                        updates.put("/conversations/" + conversationId, conversation);
                        updates.put("/userConversations/" + userLogado + "/" + conversationId, true);
                        updates.put("/userConversations/" + userDestino + "/" + conversationId, true);
                        updates.put("/productConversations/" + productId + "/" + conversationId, true);

                        db.updateChildren(updates).addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                iniciarChat(); // só inicia depois de criar
                            } else {
                                Log.e("ChatActivity", "Erro ao criar conversa e índices: " + task.getException().getMessage());
                                Toast.makeText(getApplicationContext(), "Erro ao iniciar chat.", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        Log.e("ChatActivity", "Erro ao recuperar produto para denormalização: " + error.getMessage());
                        Toast.makeText(getApplicationContext(), "Erro ao iniciar chat.", Toast.LENGTH_SHORT).show();
                    }
                });

            } else {
                iniciarChat(); // já existe → inicia direto
            }

        });
    }

    private void configuracao_navegationbar_statusbar() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.azul2));
            window.setNavigationBarColor(ContextCompat.getColor(this, R.color.cinza_nav_bar));
        }


        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void recuperarUsuarioLogado(Runnable onComplete) {

        usuarioLogadoId = ConfiguracaoFirebase.getIdUsuario();

        if (usuarioLogadoId == null) {
            finish();
            return;
        }

        DatabaseReference usuarioRef = ConfiguracaoFirebase
                .getFirebaseDatabase()
                .child("usuarios")
                .child(usuarioLogadoId);

        usuarioRef.addListenerForSingleValueEvent(new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                usuarioLogado = snapshot.getValue(UsuarioModel.class);

                if (usuarioLogado != null) {
                    onComplete.run();

                } else {
                    Toast.makeText(getApplicationContext(),"Erro ao carregar usuário.", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getApplicationContext(),error.getMessage(),Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void esconderComponentes() {
        nome_loja.setVisibility(INVISIBLE);
        nome_produto.setVisibility(INVISIBLE);
        preco_produto.setVisibility(INVISIBLE);
        n_vendas.setVisibility(INVISIBLE);
        foto_produto.setVisibility(INVISIBLE);
        foto_chat.setVisibility(INVISIBLE);
        MensagemChat.setVisibility(INVISIBLE);
        recyclerViewChat.setVisibility(INVISIBLE);
        btnVoltar.setVisibility(INVISIBLE);
    }
    private void inicializacao(){
        textNomeChat = findViewById(R.id.textNomeChat);
        nome_loja = findViewById(R.id.nome_loja_chat);
        nome_produto =  findViewById(R.id.nome_produto_chat);
        preco_produto =  findViewById(R.id.textView132);
        n_vendas =  findViewById(R.id.textView120);
        foto_produto = findViewById(R.id.foto_produto);
        foto_chat = findViewById(R.id.imageViewChat);
        MensagemChat = findViewById(R.id.editMensagemChat);
        recyclerViewChat = findViewById(R.id.recyclerViewChat);
        btnVoltar = findViewById(R.id.floatingActionButton6);
        cardView35 = findViewById(R.id.cardView35);
        mainLayout = findViewById(R.id.main_chat);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (mensagensRef != null && childEventListenerMensagens != null) {
            mensagensRef.removeEventListener(childEventListenerMensagens);
        }
    }

}
