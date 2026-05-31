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
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.BannerModel;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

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
    private SwitchMaterial switchBanner;
    private BannerModel bannerSelecionado;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastrar_banners);

        storage = ConfiguracaoFirebase.getStorage();

        inicializacao();

        configuracao_navegationbar_statusbar(); // FALTAVA ISSO
        bannerSelecionado = (BannerModel) getIntent().getSerializableExtra("bannerSelecionado");

        if (bannerSelecionado != null) {
            configurarEdicao();
        }
        configurando_acoes_click();
    }

    private void configurarEdicao() {

        banner = bannerSelecionado; // usa o mesmo objeto

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Editar Banner");
        }
        btnPupliBanner.setText("Salvar alterações");

        editTituloBanner.setText(bannerSelecionado.getTitulo());

        switchBanner.setChecked(bannerSelecionado.isAtivo());

        List<String> fotos = bannerSelecionado.getFotos();

        if (fotos != null && fotos.size() > 0) {
            Picasso.get()
                    .load(fotos.get(0))
                    .into(imgBanner);
        }
    }

    private void configurando_acoes_click() {
        imgBanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                escolherImagem();
            }
        });

        btnPupliBanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                validarDadosBanner();
            }
        });
    }
    public void escolherImagem(){
        Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        selecionarImagemLauncher.launch(i);
    }
    private ActivityResultLauncher<Intent> selecionarImagemLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {

                        if (result.getResultCode() == RESULT_OK) {

                            Intent data = result.getData();

                            if (data != null) {
                                Uri imagemSelecionada = data.getData();

                                imgBanner.setImageURI(imagemSelecionada);

                                listaFotosRecuperadas.clear();
                                listaFotosRecuperadas.add(imagemSelecionada.toString());
                            }
                        }
                    }
            );
    public void validarDadosBanner(){

        banner = configurarBanner();

        if (banner.getTitulo().isEmpty()) {
            exibirMensagemErro("Preencha o campo título");
            return;
        }

        if (listaFotosRecuperadas.isEmpty() && bannerSelecionado == null) {
            exibirMensagemErro("Selecione ao menos uma foto.");
            return;
        }

        if (bannerSelecionado == null) {
            // novo banner precisa definir ordem
            definirOrdemBanner();

        } else {
            // edição não altera ordem
            if (!listaFotosRecuperadas.isEmpty()) {
                salvarBanner();
            } else {
                banner.salvar();
                finish();
            }
        }
    }

    private void definirOrdemBanner(){

        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("meus_banners")
                .child(ConfiguracaoFirebase.getIdUsuario());

        ref.orderByChild("order").limitToLast(1)
                .addListenerForSingleValueEvent(new ValueEventListener() {

                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        int ultimoOrder = 0;

                        for (DataSnapshot ds : snapshot.getChildren()) {
                            BannerModel b = ds.getValue(BannerModel.class);
                            if (b != null) {
                                ultimoOrder = b.getOrder();
                            }
                        }

                        banner.setOrder(ultimoOrder + 1);

                        if (!listaFotosRecuperadas.isEmpty()) {
                            salvarBanner();
                        } else {
                            banner.salvar();
                            finish();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
    }

    public void exibirMensagemErro(String mensagem){
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }
    public BannerModel configurarBanner(){

        if (bannerSelecionado != null) {
            banner = bannerSelecionado;
        } else {
            banner = new BannerModel();
        }

        banner.setTitulo(editTituloBanner.getText().toString());
        banner.setAtivo(switchBanner.isChecked());

        return banner;
    }

    public void salvarBanner(){

        dialog = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage(bannerSelecionado == null ?
                        "Salvando banner" :
                        "Atualizando banner")
                .setCancelable(false)
                .build();
        dialog.show();

        listaURLFotos.clear();

        for (int i=0; i < listaFotosRecuperadas.size(); i++){
            String urlImagem = listaFotosRecuperadas.get(i);
            int tamanhoLista = listaFotosRecuperadas.size();
            salvarFotoStorege(urlImagem, tamanhoLista, i+1);
        }
    }
    private void salvarFotoStorege(String urlString, int totalFotos, int contador) {

        StorageReference imagemRef = storage.child("imagens")
                .child("banners")
                .child(ConfiguracaoFirebase.getIdUsuario())
                .child(banner.getIdBanner())
                .child(UUID.randomUUID().toString() + ".jpeg");

        UploadTask uploadTask = imagemRef.putFile(Uri.parse(urlString));

        uploadTask.addOnSuccessListener(taskSnapshot ->
                imagemRef.getDownloadUrl().addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        String urlConvertida = task.getResult().toString();
                        listaURLFotos.add(urlConvertida);

                        if (totalFotos == listaURLFotos.size()) {

                            banner.setFotos(new ArrayList<>(listaURLFotos));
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

    private void inicializacao() {

        switchBanner = findViewById(R.id.switchBanner);
        toolbar = findViewById(R.id.toolbar_meu_carrinho);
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