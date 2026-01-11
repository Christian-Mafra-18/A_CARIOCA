package com.boss.analyticsacademy.activitys;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.helper.Base64Custom;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.UsuarioModel;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;


public class CadastroActivity extends AppCompatActivity {
    private Button btnJatenhoConta, btnCadastrar;
    private EditText txtNome, txtEmail, txtSenha, txtConfirmeSenha, txtTelefone;
    private FirebaseAuth autenticacao;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastro);

        inicializacao();

        configuracao_navegationbar_statusbar();

        btnJatenhoConta.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
                Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                startActivity(intent);
            }
        });

        btnCadastrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(!txtNome.getText().toString().isEmpty()){
                    if(!txtEmail.getText().toString().isEmpty()){
                        if(!txtTelefone.getText().toString().isEmpty()){
                            if(!txtSenha.getText().toString().isEmpty()){
                                if(txtConfirmeSenha.getText().toString().equals(txtConfirmeSenha.getText().toString())){
                                    if(txtSenha.getText().toString().equals(txtConfirmeSenha.getText().toString())){
                                        cadastrarUsuario(new UsuarioModel(txtNome.getText().toString(), txtEmail.getText().toString(), txtSenha.getText().toString(), txtTelefone.getText().toString()));
                                    }else{
                                        Toast.makeText(getApplicationContext(), "Senhas incompatíveis", Toast.LENGTH_SHORT).show();
                                    }
                                }else{
                                    Toast.makeText(getApplicationContext(), "Confirme sua senha", Toast.LENGTH_SHORT).show();
                                }
                            }else{
                                Toast.makeText(getApplicationContext(), "Informe uma senha", Toast.LENGTH_SHORT).show();
                            }
                        }else{
                            Toast.makeText(getApplicationContext(), "Informe uma senha", Toast.LENGTH_SHORT).show();
                        }
                    }else{
                        Toast.makeText(getApplicationContext(), "Informe seu email", Toast.LENGTH_SHORT).show();
                    }
                }else{
                    Toast.makeText(getApplicationContext(), "Informe seu nome", Toast.LENGTH_SHORT).show();
                }
            }
        });

    }


    public void inicializacao(){
        btnJatenhoConta = findViewById(R.id.btnJatenhoConta);
        txtNome = findViewById(R.id.txtNome);
        txtEmail = findViewById(R.id.txtEmail);
        txtTelefone = findViewById(R.id.txtTelefone);
        txtSenha = findViewById(R.id.txtSenha);
        btnCadastrar = findViewById(R.id.btnCadastrar);
        txtConfirmeSenha = findViewById(R.id.txtConfirmeSenha);
    }

    private void configuracao_navegationbar_statusbar() {
        if (Build.VERSION.SDK_INT >= 19 && Build.VERSION.SDK_INT < 2) {
            setWindowsFlag(this, WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS, true);
        }
        if (Build.VERSION.SDK_INT >= 19) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
        if (Build.VERSION.SDK_INT < 2) {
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
    public void cadastrarUsuario(UsuarioModel novoCadastro){
        autenticacao = ConfiguracaoFirebase.getFirebaseAutentificacao();
        autenticacao.createUserWithEmailAndPassword(novoCadastro.getEmail(),novoCadastro.getSenha())
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if(task.isSuccessful()){
                            String idUsuario = Base64Custom.codificarBase64(novoCadastro.getEmail());
                            novoCadastro.setIdUsuario(idUsuario);
                            novoCadastro.salvar();
                            finish();
                            abrirTelaPrincipal();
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

    private void abrirTelaPrincipal(){
        startActivity(new Intent(getApplicationContext(), PrincipalActivity.class));
        this.finish();
    }

}