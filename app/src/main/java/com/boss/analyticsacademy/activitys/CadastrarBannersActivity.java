package com.boss.analyticsacademy.activitys;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.BannerModel;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.List;

import dmax.dialog.SpotsDialog;

public class CadastrarBannersActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private Button btnPupliBanner;
    private ImageView imgBanner;
    private EditText editTituloBanner;
    private BannerModel banner;
    private List<String> listaFotosRecuperadas = new ArrayList<>();
    private android.app.AlertDialog dialog;
    private StorageReference storage;
    private List<String> listaURLFotos = new ArrayList<>();



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_cadastrar_banners);
        storage = ConfiguracaoFirebase.getStorage();

        inicializacao();

        configuracao_navegationbar_statusbar();

        configurando_acoes_click();
    }

    private void configurando_acoes_click() {
        imgBanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                escolherImagem(1);
            }
        });

        btnPupliBanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                validarDadosBanner();
            }
        });
    }
    public void escolherImagem(int requestCode){
        Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(i,requestCode);
    }

    public void validarDadosBanner(){
        banner = configurarBanner();

        if (!listaFotosRecuperadas.isEmpty()) {
            if (!banner.getTitulo().isEmpty()) {
                salvarBanner();
            } else { exibirMensagemErro("Preencha o campo título"); }
        } else { exibirMensagemErro("Selecione ao menos uma foto."); }
    }

    public void exibirMensagemErro(String mensagem){
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }
    public BannerModel configurarBanner(){
        String titulo = editTituloBanner.getText().toString();

        BannerModel banner = new BannerModel();
        banner.setTitulo(titulo);

        return banner;
    }

    public void salvarBanner(){
        dialog = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Salvando novo Banner")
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
                .child("banners")
                .child(banner.getIdBanner())
                .child("imagem" + contador + ".jpeg");

        UploadTask uploadTask = imagemRef.putFile(Uri.parse(urlString));

        uploadTask.addOnSuccessListener(taskSnapshot ->
                imagemRef.getDownloadUrl().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String urlConvertida = task.getResult().toString();
                        listaURLFotos.add(urlConvertida);

                        if (totalFotos == listaURLFotos.size()) {
                            banner.setFotos(listaURLFotos);
                            banner.salvar();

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

            imgBanner.setImageURI(imagemSelecionada);
            listaFotosRecuperadas.add(caminhoImagem);
        }
    }
    private void inicializacao() {

        toolbar = findViewById(R.id.toolbar4);
        btnPupliBanner = findViewById(R.id.btnPuplicarBanner);
        imgBanner = findViewById(R.id.imgBannerAdapter);
        editTituloBanner = findViewById(R.id.editTituloBanner);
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