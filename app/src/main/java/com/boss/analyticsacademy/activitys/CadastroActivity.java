package com.boss.analyticsacademy.activitys;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.UsuarioModel;
import com.boss.analyticsacademy.session.UsuarioSession;
import com.boss.analyticsacademy.utils.ValidationUtils;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import de.hdodenhof.circleimageview.CircleImageView;
import dmax.dialog.SpotsDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

public class CadastroActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private View mainLayout;
    private Button btnJatenhoConta, btnCadastrar, btnSalvarAvatar, btnEntrar;
    private MaterialButton btnGoogleLogin;
    private EditText txtNome, txtEmail, txtSenha, txtWhatsapp, editTextEmailAcessar, editTextSenhaAcessar;
    private FirebaseAuth autenticacao;
    private CircleImageView profileImage;
    private List<CircleImageView> avatarOptions = new ArrayList<>();
    private String selectedAvatarUrl = ""; // To store the selected avatar's URL or identifier

    private TextView txtCriarConta, txtTermoDeUsu, txtTitulo, txtEsqueceuSenha;
    private LinearLayout linearLayoutCriarConta, linearlayoutAcessarConta, linearLayoutEscolherAvatar;
    private FloatingActionButton fabBackCadastro;
    private CheckBox checkBoxPermissao;
    private boolean camposExpandidos = false;
    private TextInputLayout layoutNome, layoutWhatsapp, layoutSenha, layoutEmail;
    private FirebaseAuth auth;
    private GoogleSignInClient googleSignInClient;
    private final int RC_SIGN_IN = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro);

        inicializacao();

        configuracao_navegationbar_statusbar();
        configurandoJanela();
        configurar_butoes();

        setupAvatarSelection();

        selectLayout(linearlayoutAcessarConta);

        configurarFirebaseGoogle();
    }

    private void configurarFirebaseGoogle() {
        auth = ConfiguracaoFirebase.getFirebaseAutentificacao();

        GoogleSignInOptions gso =
                new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestIdToken(getString(R.string.default_web_client_id))
                        .requestEmail()
                        .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        btnGoogleLogin.setOnClickListener(v -> signInGoogle());
    }

    private void signInGoogle() {

        Intent signInIntent = googleSignInClient.getSignInIntent();

        startActivityForResult(signInIntent, RC_SIGN_IN);


    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {

            Task<GoogleSignInAccount> task =
                    GoogleSignIn.getSignedInAccountFromIntent(data);

            try {

                GoogleSignInAccount account =
                        task.getResult(ApiException.class);

                firebaseAuthWithGoogle(account.getIdToken());

            } catch (ApiException e) {

                Toast.makeText(this,
                        "Erro Google: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {

        AuthCredential credential =
                GoogleAuthProvider.getCredential(idToken, null);

        auth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser firebaseUser = auth.getCurrentUser();

                        if (firebaseUser == null) {
                            Toast.makeText(this,
                                    "Erro ao obter usuário",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        String uid = firebaseUser.getUid();

                        DatabaseReference usuarioRef =
                                ConfiguracaoFirebase
                                        .getFirebaseDatabase()
                                        .child("usuarios")
                                        .child(uid);

                        usuarioRef.addListenerForSingleValueEvent(
                                new ValueEventListener() {

                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                                        // Usuário ainda não existe no Database
                                        if (!snapshot.exists()) {

                                            UsuarioModel usuario = new UsuarioModel();

                                            usuario.setIdUsuario(uid);

                                            usuario.setNome(
                                                    firebaseUser.getDisplayName()
                                            );

                                            usuario.setEmail(
                                                    firebaseUser.getEmail()
                                            );

                                            usuario.setFoto(
                                                    firebaseUser.getPhotoUrl() != null
                                                            ? firebaseUser.getPhotoUrl().toString()
                                                            : ""
                                            );

                                            usuario.setAdmin(false);

                                            usuario.salvar();
                                        }

                                        Toast.makeText(
                                                CadastroActivity.this,
                                                "Bem-vindo " + firebaseUser.getDisplayName(),
                                                Toast.LENGTH_LONG
                                        ).show();

                                        Intent intent = new Intent();

                                        setResult(RESULT_OK, intent);

                                        finish();
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {

                                        Toast.makeText(
                                                CadastroActivity.this,
                                                "Erro ao salvar usuário",
                                                Toast.LENGTH_LONG
                                        ).show();
                                    }
                                });

                    } else {

                        Toast.makeText(this,
                                "Falha na autenticação",
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
    private void expandirCamposCadastro() {

        if (camposExpandidos) return;

        camposExpandidos = true;

        mostrarCampoComAnimacao(layoutNome, 0);

        mostrarCampoComAnimacao(layoutWhatsapp, 0);

        mostrarCampoComAnimacao(layoutSenha, 0);

        mostrarCampoComAnimacao(checkBoxPermissao, 0);

        mostrarCampoComAnimacao(txtTermoDeUsu, 0);

        mostrarCampoComAnimacao(btnCadastrar, 0);
    }

    private void mostrarCampoComAnimacao(View view, long delay) {

        view.postDelayed(() -> {

            AutoTransition transition = new AutoTransition();
            transition.setDuration(100);

            view.setVisibility(VISIBLE);

            TransitionManager.beginDelayedTransition(
                    linearLayoutCriarConta,
                    transition
            );


        }, delay);
    }


    private void configurar_butoes() {
        btnGoogleLogin.setOnClickListener(v -> signInGoogle());

//        btnJatenhoConta.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//                finish();
//                Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
//                startActivity(intent);
//            }
//        });

        txtEsqueceuSenha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String email = editTextEmailAcessar.getText().toString().trim();

                if (ValidationUtils.isEmpty(email)) {

                    editTextEmailAcessar.setError("Digite seu email");
                    editTextEmailAcessar.requestFocus();
                    return;
                }

                if (!ValidationUtils.isValidEmail(email)) {

                    editTextEmailAcessar.setError("Email inválido");
                    editTextEmailAcessar.requestFocus();
                    return;
                }

                auth = ConfiguracaoFirebase.getFirebaseAutentificacao();
                auth.setLanguageCode("pt");
                auth.sendPasswordResetEmail(email).addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(CadastroActivity.this,"Email de recuperação enviado!",Toast.LENGTH_LONG).show();
                            } else {
                                Toast.makeText(CadastroActivity.this,"Erro ao enviar email",Toast.LENGTH_LONG).show();
                            }
                        });
            }
        });

        btnEntrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                String email = Objects.requireNonNull(editTextEmailAcessar.getText())
                        .toString()
                        .trim();

                String senha = Objects.requireNonNull(editTextSenhaAcessar.getText())
                        .toString()
                        .trim();

                // Limpa erros anteriores
                editTextEmailAcessar.setError(null);
                editTextSenhaAcessar.setError(null);

                boolean isValid = true;

                // Validação do email
                if (ValidationUtils.isEmpty(email)) {

                    editTextEmailAcessar.setError("Campo obrigatório");
                    editTextEmailAcessar.requestFocus();
                    isValid = false;

                } else if (!ValidationUtils.isValidEmail(email)) {

                    editTextEmailAcessar.setError("Email inválido");
                    editTextEmailAcessar.requestFocus();
                    isValid = false;
                }

                // Validação da senha
                if (ValidationUtils.isEmpty(senha)) {

                    editTextSenhaAcessar.setError("Campo obrigatório");

                    if (isValid) {
                        editTextSenhaAcessar.requestFocus();
                    }

                    isValid = false;
                }

                // Se tudo estiver válido
                if (isValid) {
                    validarLogin(email, senha);
                }
            }
        });

        btnCadastrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (ValidationUtils.isEmpty(Objects.requireNonNull(txtNome.getText()).toString().trim())) {
                    txtNome.setError("Campo obrigatório");
                } else if (!ValidationUtils.isValidEmail(Objects.requireNonNull(txtEmail.getText()).toString().trim())) {
                    txtEmail.setError("Campo obrigatório");
                } else if (ValidationUtils.isEmpty(Objects.requireNonNull(txtSenha.getText()).toString().trim())) {
                    txtSenha.setError("Campo obrigatório");
                } else if (ValidationUtils.isEmpty(Objects.requireNonNull(txtWhatsapp.getText()).toString().trim())) {
                    txtWhatsapp.setError("Campo obrigatório");
                } else {
                        selectLayout(linearLayoutEscolherAvatar);
                }
            }
        });




        btnSalvarAvatar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Dialog dialog = new SpotsDialog.Builder()
                        .setContext(CadastroActivity.this)
                        .setMessage("Estamos quase lá...")
                        .setCancelable(false)
                        .build();
                dialog.show();


                String nome = txtNome.getText().toString();
                String email = txtEmail.getText().toString();
                String telefone = txtWhatsapp.getText().toString();


                UsuarioModel novoCadastro = new UsuarioModel(nome, email, telefone, false);
                novoCadastro.setFoto(selectedAvatarUrl);
                cadastrarUsuario(novoCadastro, dialog);


            }
        });

        txtEmail.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                expandirCamposCadastro();
            }
        });

        txtCriarConta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                selectLayout(linearLayoutCriarConta);
            }
        });


    }
    public void validarLogin(String email, String senha){
        auth = ConfiguracaoFirebase.getFirebaseAutentificacao();
        auth.signInWithEmailAndPassword(email,senha).addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {

                    DatabaseReference usuarioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                                    .child("usuarios")
                                            .child(ConfiguracaoFirebase.getIdUsuario());

                    usuarioRef.addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            UsuarioSession.setUsuario(snapshot.getValue(UsuarioModel.class));

                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            UsuarioSession.setUsuario(null);
                        }
                    });

                    Intent intent = new Intent();
                    setResult(RESULT_OK, intent);
                    finish();
                }else {
                    String excecao = "";
                    try {
                        throw task.getException();
                    } catch (FirebaseAuthInvalidUserException e) {
                        excecao = "Este usuário não está cadastrado.";
                    } catch (FirebaseAuthInvalidCredentialsException e){
                        excecao = "Email ou senha não correspondem a um usuário cadastrado.";
                    }catch (Exception e) {
                        e.getMessage();
                        e.printStackTrace();
                    }
                    Toast.makeText(getApplicationContext(), excecao, Toast.LENGTH_SHORT).show();

                }
            }
        });
    }

    private void selectLayout(View view) {

        linearLayoutCriarConta.setVisibility(GONE);
        linearlayoutAcessarConta.setVisibility(GONE);
        linearLayoutEscolherAvatar.setVisibility(GONE);

        view.setVisibility(VISIBLE);

        // LOGIN
        if (view == linearlayoutAcessarConta) {

            txtTitulo.setText("Entre e aproveite!");
            fabBackCadastro.setVisibility(VISIBLE);
            fabBackCadastro.setOnClickListener(v -> finish());

        }

        // CRIAR CONTA
        else if (view == linearLayoutCriarConta) {

            txtTitulo.setText("Crie sua conta");
            fabBackCadastro.setVisibility(VISIBLE);
            fabBackCadastro.setOnClickListener(v ->
                    selectLayout(linearlayoutAcessarConta)
            );

        }

        // ESCOLHER AVATAR
        else if (view == linearLayoutEscolherAvatar) {

            txtTitulo.setText("Escolha seu avatar");
            // esconde o FAB nessa etapa
            fabBackCadastro.setVisibility(GONE);
        }
    }

    public void inicializacao(){
        toolbar = findViewById(R.id.toolbar10);
        mainLayout = findViewById(R.id.mainLayoutCadastro);
//        btnJatenhoConta = findViewById(R.id.btnJatenhoConta);
        btnSalvarAvatar = findViewById(R.id.btnSalvarAvatar);
        txtNome = findViewById(R.id.txtNome);
        txtEmail = findViewById(R.id.txtEmail);
        txtSenha = findViewById(R.id.txtSenha);
        txtEsqueceuSenha = findViewById(R.id.txtEsqueceuSenha);
        btnCadastrar = findViewById(R.id.btnCadastrar);
        profileImage = findViewById(R.id.profile_image);
        txtCriarConta = findViewById(R.id.textView108);
        linearLayoutCriarConta = findViewById(R.id.linearLayoutCriarConta);
        linearlayoutAcessarConta = findViewById(R.id.linearlayoutAcessarConta);
        linearLayoutEscolherAvatar = findViewById(R.id.linearLayoutEscolherAvatar);
        fabBackCadastro = findViewById(R.id.fabBackCadastro);
        editTextEmailAcessar = findViewById(R.id.editTextEmailAcessar);
        editTextSenhaAcessar = findViewById(R.id.editTextSenhaAcessar);
        txtWhatsapp = findViewById(R.id.edit_telefone_whatsapp);
        checkBoxPermissao = findViewById(R.id.checkBoxPermissao);
        layoutNome = findViewById(R.id.layoutNome);
        layoutWhatsapp = findViewById(R.id.layoutWhatsapp);
        layoutSenha = findViewById(R.id.layoutSenha);
        txtTermoDeUsu = findViewById(R.id.textView169);
        layoutEmail = findViewById(R.id.layoutEmail);
        txtTitulo = findViewById(R.id.textView107);
        btnEntrar = findViewById(R.id.btnEntrar);

        //
        btnGoogleLogin = findViewById(R.id.btnGoogleLogin);

        // Initialize avatar options
        avatarOptions.add(findViewById(R.id.avatar_option_1));
        avatarOptions.add(findViewById(R.id.avatar_option_2));
        avatarOptions.add(findViewById(R.id.avatar_option_3));
        avatarOptions.add(findViewById(R.id.avatar_option_4));
        avatarOptions.add(findViewById(R.id.avatar_option_5));
        avatarOptions.add(findViewById(R.id.avatar_option_6));
        avatarOptions.add(findViewById(R.id.avatar_option_7));
        avatarOptions.add(findViewById(R.id.avatar_option_8));
        avatarOptions.add(findViewById(R.id.avatar_option_9));

        // Set default selected avatar
        selectedAvatarUrl = "android.resource://" + getPackageName() + "/" + R.drawable.user_padrao;
    }

    private void setupAvatarSelection() {
        for (int i = 0; i < avatarOptions.size(); i++) {
            final int avatarIndex = i + 1;
            final CircleImageView avatarView = avatarOptions.get(i);
            avatarView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    profileImage.setImageDrawable(avatarView.getDrawable());

                    // Agora salvamos apenas o nome do arquivo que corresponde ao avatar
                    // Isso será usado para compor a URL do Storage depois
                    selectedAvatarUrl = "avatar_" + avatarIndex + ".jpg";

                    Toast.makeText(getApplicationContext(), "Avatar " + avatarIndex + " selecionado!", Toast.LENGTH_SHORT).show();
                }
            });
        }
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
            mainLayout.setPadding(
                    mainLayout.getPaddingLeft(),
                    mainLayout.getPaddingTop(),
                    mainLayout.getPaddingRight(),
                    systemBarsInsets.bottom
            );

            return insets;
        });
    }

    private void configuracao_navegationbar_statusbar() {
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
        getWindow().setNavigationBarColor(ContextCompat.getColor(getApplicationContext(), R.color.gray));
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
    public void cadastrarUsuario(UsuarioModel novoCadastro, Dialog dialog){
        autenticacao = ConfiguracaoFirebase.getFirebaseAutentificacao();
        autenticacao.createUserWithEmailAndPassword(novoCadastro.getEmail(),txtSenha.getText().toString())
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (dialog != null && dialog.isShowing()) dialog.dismiss();

                        if(task.isSuccessful()){

                            String uid = task.getResult().getUser().getUid();

                            // 1. Definimos o seu bucket e o caminho da imagem
                            String bucket = "analyticsacademy-53039e0f.firebasestorage.app";

                            // 2. Montamos o caminho seguindo sua lógica: imagens/avatares/uid/nome_avatar.jpg
                            // O %2F é o código para a barra "/" na URL
                            String pastaRaiz = "imagens";
                            String subPasta = "avatares";
                            String caminhoFormatado = pastaRaiz + "%2F" + subPasta + "%2F" + uid + "%2F" + selectedAvatarUrl;

                            // 3. Montamos a URL pública final
                            String urlFinal = "https://firebasestorage.googleapis.com/v0/b/" + bucket + "/o/" + caminhoFormatado + "?alt=media";

                            // 4. Atualizamos o objeto e salvamos no Database
                            novoCadastro.setIdUsuario(uid );
                            novoCadastro.setFoto(urlFinal);
                            novoCadastro.setTelefone(txtWhatsapp.getText().toString());

                            novoCadastro.salvar();

                            Toast.makeText(CadastroActivity.this, "Cadastro realizado com sucesso!", Toast.LENGTH_SHORT).show();
                            voltarTelaPrincipal();
                        }else{
                            String excecao = "";
                            try{
                                throw task.getException();
                            }catch (FirebaseAuthWeakPasswordException e){
                                excecao = "Digite uma senha mais forte";
                            }catch (FirebaseAuthInvalidCredentialsException e){
                                excecao = "Digite um email válido";
                            }catch (FirebaseAuthUserCollisionException e){
                                excecao = "Esta conta já foi cadastrada";
                            } catch (Exception e) {
                                e.getMessage();
                                e.printStackTrace();
                            }
                            Toast.makeText(getApplicationContext(), excecao, Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void voltarTelaPrincipal(){
        Intent intent = new Intent();
        setResult(RESULT_OK, intent);
        finish();
    }

}