package com.boss.analyticsacademy.activitys;

import android.Manifest;
import android.app.Activity;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;

import com.boss.analyticsacademy.model.CategoriaModel;
import com.google.android.material.switchmaterial.SwitchMaterial;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.blackcat.currencyedittext.CurrencyEditText;
import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.helper.Permissoes;
import com.boss.analyticsacademy.model.AnuncioModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Picasso;

import androidx.appcompat.widget.Toolbar;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;

import dmax.dialog.SpotsDialog;

public class CadastrarAnuncioActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private Button btnCadastrarAnuncio;
    private ImageView image1, image2, image3, image4;
    private Spinner campoEstado, campoCategorias;
    private CurrencyEditText campoValor;
    private EditText campoTelefone, campoEstoque, campoTitulo, campoDescricao;
    private String[] permissoes = new String[]{
            Manifest.permission.READ_EXTERNAL_STORAGE
            //,Manifest.permission.CAMERA
    };
    private List<String> listaFotosRecuperadas = new ArrayList<>();
    private List<String> listaURLFotos = new ArrayList<>();
    private AnuncioModel anuncio;
    private StorageReference storage;
    private android.app.AlertDialog dialog;
    private SwitchMaterial switchAnuncio;
    private Boolean ativo = true;
    private DatabaseReference categoriasRef;
    private AnuncioModel anuncioSelecionado;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastrar_anuncio);

        Permissoes.validarPermissoes(permissoes, this, 1);

        storage = ConfiguracaoFirebase.getStorage();

        inicializacao();
        configuracao_navegationbar_statusbar();

        anuncioSelecionado = (AnuncioModel) getIntent().getSerializableExtra("anuncioSelecionado");

        carregarDadosSpinner();

        if(anuncioSelecionado != null){
            configurarEdicao();
        }

        configurando_acoes_click();
    }

    private void configurarEdicao(){

        getSupportActionBar().setTitle("Editar Anúncio");
        btnCadastrarAnuncio.setText("Salvar alterações");

        campoTitulo.setText(anuncioSelecionado.getTitulo());
        campoDescricao.setText(anuncioSelecionado.getDescricao());
        campoTelefone.setText(anuncioSelecionado.getTelefone());
        campoEstoque.setText(String.valueOf(anuncioSelecionado.getEstoque()));

        campoValor.setText(anuncioSelecionado.getValorString());

        switchAnuncio.setChecked(anuncioSelecionado.isAtivo());

        // carregar imagens
        List<String> fotos = anuncioSelecionado.getFotos();

        if(fotos.size() > 0){
            Picasso.get().load(fotos.get(0)).into(image1);
        }

        if(fotos.size() > 1){
            Picasso.get().load(fotos.get(1)).into(image2);
        }

        if(fotos.size() > 2){
            Picasso.get().load(fotos.get(2)).into(image3);
        }

        if(fotos.size() > 3){
            Picasso.get().load(fotos.get(3)).into(image4);
        }


    }

    private void salvarAnuncio(){

        dialog = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Salvando Anúncio")
                .setCancelable(false)
                .build();
        dialog.show();

        // garante que o anúncio está configurado
        anuncio = configurarAnuncio();

        // Se não escolheu novas fotos
        if(listaFotosRecuperadas.size() == 0){

            if(anuncioSelecionado != null){
                anuncio.setFotos(anuncioSelecionado.getFotos());
            }

            anuncio.salvar();
            dialog.dismiss();
            finish();
            return;
        }

        for (int i=0; i < listaFotosRecuperadas.size(); i++){
            String urlImagem = listaFotosRecuperadas.get(i);
            int tamanhoLista = listaFotosRecuperadas.size();
            salvarFotoStorege(urlImagem, tamanhoLista, i+1);
        }
    }
    private void salvarFotoStorege(String urlString, int totalFotos, int contador) {

        StorageReference imagemRef = storage.child("imagens")
                .child("anuncios")
                .child(anuncio.getIdAnuncio())
                .child("imagem" + contador + ".jpeg");

        UploadTask uploadTask = imagemRef.putFile(Uri.parse(urlString));

        uploadTask.addOnSuccessListener(taskSnapshot ->
                imagemRef.getDownloadUrl().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String urlConvertida = task.getResult().toString();
                        listaURLFotos.add(urlConvertida);

                        if (totalFotos == listaURLFotos.size()) {
                            anuncio.setFotos(listaURLFotos);
                            anuncio.salvar();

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
    private void validarDadosAnuncio(){
        anuncio = configurarAnuncio();
        long valor = campoValor.getRawValue();

        if (listaFotosRecuperadas.size() != 0 || anuncioSelecionado != null) {
            if (!anuncio.getEstado().isEmpty() && !anuncio.getEstado().equals("Estado")) {
                if (!anuncio.getCategoria().isEmpty() && !anuncio.getCategoria().equals("Categoria")) {
                    if (!anuncio.getTitulo().isEmpty()) {
                        if (valor > 0) {
                            if (anuncio.getEstoque() >= 0) {
                                if (!anuncio.getTelefone().isEmpty() && anuncio.getTelefone().toString().length() == 15) {
                                    if (!anuncio.getDescricao().isEmpty()) {
                                        salvarAnuncio();
                                    } else {
                                        exibirMensagemErro("insira uma descrição do seu produto");
                                    }
                                } else {
                                    exibirMensagemErro("Informe seu número válido para contato");
                                }
                            }
                        } else {
                            exibirMensagemErro("Preencha com o valor do produto");
                        }
                    } else {
                        exibirMensagemErro("Preencha o campo nome");
                    }
                } else {
                    exibirMensagemErro("Preencha o campo categoria");
                }
            } else {
                exibirMensagemErro("Preencha o campo Estado.");
            }
        } else {
            exibirMensagemErro("Selecione ao menos uma foto.");
        }
    }

    private AnuncioModel configurarAnuncio() {

        if(anuncioSelecionado != null){
            anuncio = anuncioSelecionado;
        }else{
            anuncio = new AnuncioModel();

            ativo = switchAnuncio.isChecked();
            String estado = campoEstado.getSelectedItem().toString();
            String categoria = campoCategorias.getSelectedItem().toString();
            String titulo = campoTitulo.getText().toString();
            String telefone = campoTelefone.getText().toString();
            String descricao = campoDescricao.getText().toString();
            String estoqueTexto = campoEstoque.getText().toString();

            int estoque = 0;

            if(!estoqueTexto.isEmpty()){
                estoque = Integer.parseInt(estoqueTexto);
            }
            // Valor
            long valorEmCentavos = campoValor.getRawValue(); // ex: 12345

            BigDecimal valorDecimal = BigDecimal
                    .valueOf(valorEmCentavos)
                    .divide(BigDecimal.valueOf(100));

            NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
            String valorFormatado = format.format(valorDecimal);

            anuncio.setAtivo(ativo);
            anuncio.setEstado(estado);
            anuncio.setCategoria(categoria);
            anuncio.setTitulo(titulo);
            anuncio.setTelefone(telefone);
            anuncio.setEstoque(estoque);
            anuncio.setDescricao(descricao);
            anuncio.setVendidos(0);
            anuncio.setAvaliacao(0.0);
            anuncio.setValor(valorFormatado, valorEmCentavos);
            anuncio.setIdVendedor(ConfiguracaoFirebase.getIdUsuario());
        }

        // SALVA OS DOIS
        return anuncio;
    }

    private void configurando_acoes_click() {
        image1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                escolherImagem(1);
            }
        });
        image2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                escolherImagem(2);
            }
        });
        image3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                escolherImagem(3);
            }
        });
        image4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                escolherImagem(4);
            }
        });
        btnCadastrarAnuncio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                validarDadosAnuncio();
            }
        });
    }

    public void exibirMensagemErro(String mensagem){
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }

    private void carregarDadosSpinner() {
        // Spinner de estados
        String[] estados = getResources().getStringArray(R.array.estados);
        ArrayAdapter<String> adapter_estado =
                new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, estados);

        adapter_estado.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        campoEstado.setAdapter(adapter_estado);

        if (anuncioSelecionado != null) {

            int posicaoEstado = adapter_estado.getPosition(anuncioSelecionado.getEstado());

            if (posicaoEstado >= 0) {
                campoEstado.setSelection(posicaoEstado);
            }

        }


        // Spinner de categorias
        categoriasRef = ConfiguracaoFirebase
                .getFirebaseDatabase()
                .child("categorias");

        categoriasRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                List<String> listaCategorias = new ArrayList<>();

                listaCategorias.add("Categoria"); // item padrão

                for (DataSnapshot dados : snapshot.getChildren()) {

                    CategoriaModel categoria = dados.getValue(CategoriaModel.class);

                    if (categoria != null) {
                        listaCategorias.add(categoria.getTitulo());
                    }
                }

                ArrayAdapter<String> adapter_categoria =
                        new ArrayAdapter<>(
                                CadastrarAnuncioActivity.this,
                                android.R.layout.simple_spinner_item,
                                listaCategorias
                        );

                adapter_categoria.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                campoCategorias.setAdapter(adapter_categoria);

                if (anuncioSelecionado != null) {

                    int posicao = listaCategorias.indexOf(anuncioSelecionado.getCategoria());

                    if (posicao >= 0) {
                        campoCategorias.setSelection(posicao);
                    }

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        for (int permissaoResultados : grantResults){
            if (permissaoResultados == PackageManager.PERMISSION_DENIED) {
                alertaValidacaoPermissao();
            }
        }
    }

    private void alertaValidacaoPermissao(){
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Permissões Negadas");
        builder.setMessage("Para utilizar o app é necessáario aceitar as permissões");
        builder.setCancelable(false);
        builder.setPositiveButton("Confirmar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                finish();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    public void escolherImagem(int requestCode){
        Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(i,requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == Activity.RESULT_OK && data != null) {

            Uri imagemSelecionada = data.getData();
            String caminhoImagem = imagemSelecionada.toString();

            switch (requestCode) {

                case 1:
                    image1.setImageURI(imagemSelecionada);
                    adicionarOuSubstituirFoto(0, caminhoImagem);
                    break;

                case 2:
                    image2.setImageURI(imagemSelecionada);
                    adicionarOuSubstituirFoto(1, caminhoImagem);
                    break;

                case 3:
                    image3.setImageURI(imagemSelecionada);
                    adicionarOuSubstituirFoto(2, caminhoImagem);
                    break;

                case 4:
                    image4.setImageURI(imagemSelecionada);
                    adicionarOuSubstituirFoto(3, caminhoImagem);
                    break;
            }
        }
    }

    private void adicionarOuSubstituirFoto(int posicao, String caminhoImagem){

        while(listaFotosRecuperadas.size() <= posicao){
            listaFotosRecuperadas.add(null);
        }

        listaFotosRecuperadas.set(posicao, caminhoImagem);
    }

    private void configuracao_navegationbar_statusbar() {
        setSupportActionBar(toolbar);

        // Configura a cor da Status Bar e Navigation Bar para versões antigas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.azul));
            window.setNavigationBarColor(ContextCompat.getColor(this, R.color.gray));
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void inicializacao(){
        switchAnuncio = findViewById(R.id.switchAnuncio);
        btnCadastrarAnuncio = findViewById(R.id.btnConfirmarLocal);
        toolbar = findViewById(R.id.toolbar3);
        campoCategorias = findViewById(R.id.spinner_categoria);
        campoEstado = findViewById(R.id.spinner_estado);
        campoTitulo = findViewById(R.id.editTituloBanner);
        campoValor = findViewById(R.id.currencyEditText);
        campoDescricao = findViewById(R.id.editDescricao);
        campoTelefone = findViewById(R.id.editTelefone);
        campoEstoque = findViewById(R.id.editEstoque);
        image1 = findViewById(R.id.imagemCadastro1);
        image2 = findViewById(R.id.imagemCadastro2);
        image3 = findViewById(R.id.imagemCadastro3);
        image4 = findViewById(R.id.imagemCadastro4);
    }

}