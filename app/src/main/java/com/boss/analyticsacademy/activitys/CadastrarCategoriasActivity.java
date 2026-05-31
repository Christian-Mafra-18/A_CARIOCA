package com.boss.analyticsacademy.activitys;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import com.google.android.material.switchmaterial.SwitchMaterial;

import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.CategoriaModel;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.List;

import dmax.dialog.SpotsDialog;

public class CadastrarCategoriasActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private Button btnPupliCategoria;
    private ImageView imgCategoria;
    private EditText editTituloCategoria;
    private CategoriaModel categoria;
    private List<String> listaFotosRecuperadas = new ArrayList<>();
    private android.app.AlertDialog dialog;
    private StorageReference storage;
    private List<String> listaURLFotos = new ArrayList<>();
    private SwitchMaterial switchCategoria;
    private Boolean ativo = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastrar_categorias);
        storage = ConfiguracaoFirebase.getStorage();

        inicializacao();

        configuracao_navegationbar_statusbar();

        configurando_acoes_click();

    }
    private void configurando_acoes_click() {
        imgCategoria.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                escolherImagem(1);
            }
        });

        btnPupliCategoria.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                validarDadosCategoria();
            }
        });
    }
    public void escolherImagem(int requestCode){
        Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(i,requestCode);
    }

    public void validarDadosCategoria(){
        categoria = configurarCategoria();

        if (!listaFotosRecuperadas.isEmpty()) {
            if (!categoria.getTitulo().isEmpty()) {
                salvarCategoria();
            } else { exibirMensagemErro("Preencha o campo título"); }
        } else { exibirMensagemErro("Selecione ao menos uma imagem."); }
    }

    public void exibirMensagemErro(String mensagem){
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }
    public CategoriaModel configurarCategoria(){
        String titulo = editTituloCategoria.getText().toString();
        ativo = switchCategoria.isChecked();

        CategoriaModel categoria = new CategoriaModel();
        categoria.setTitulo(titulo);
        categoria.setAtivo(ativo);

        return categoria;
    }

    public void salvarCategoria(){
        dialog = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Salvando nova categoria")
                .setCancelable(false)
                .build();
        dialog.show();


        for (int i=0; i < listaFotosRecuperadas.size(); i++){
            String urlImagem = listaFotosRecuperadas.get(i);
            int tamanhoLista = listaFotosRecuperadas.size();
            salvarFotoStorege(urlImagem, tamanhoLista, i+1);
        }
    }
    private void salvarFotoStorege(String urlString, int totalFotos, int contador) {

        StorageReference imagemRef = storage.child("imagens")
                .child("categorias")
                .child(categoria.getIdCategoria())
                .child("imagem" + contador + ".jpeg");

        UploadTask uploadTask = imagemRef.putFile(Uri.parse(urlString));

        uploadTask.addOnSuccessListener(taskSnapshot ->
                imagemRef.getDownloadUrl().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String urlConvertida = task.getResult().toString();
                        listaURLFotos.add(urlConvertida);

                        if (totalFotos == listaURLFotos.size()) {
                            categoria.setFotos(listaURLFotos);

                            categoria.salvar();

                            dialog.dismiss();
                            finish();
                        }
                    }
                })
        ).addOnFailureListener(e -> {
            e.printStackTrace();
            Toast.makeText(
                    this,
                    "Erro upload: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            Uri imagemSelecionada = data.getData();
            String caminhoImagem = imagemSelecionada.toString();

            imgCategoria.setImageURI(imagemSelecionada);
            listaFotosRecuperadas.add(caminhoImagem);
        }
    }
    private void inicializacao() {
        toolbar = findViewById(R.id.toolbar9);
        btnPupliCategoria = findViewById(R.id.btnPupliCategoria);
        imgCategoria = findViewById(R.id.imgCategoria);
        editTituloCategoria = findViewById(R.id.editTituloCategoria);
        switchCategoria = findViewById(R.id.switchCategoria);
    }

    private void configuracao_navegationbar_statusbar() {
        getWindow().setStatusBarColor(
                ContextCompat.getColor(this, R.color.azul)
        );

        getWindow().setNavigationBarColor(
                ContextCompat.getColor(this, R.color.gray)
        );

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

}