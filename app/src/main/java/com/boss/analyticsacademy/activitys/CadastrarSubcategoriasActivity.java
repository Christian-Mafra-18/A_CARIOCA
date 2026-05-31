package com.boss.analyticsacademy.activitys;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.CategoriaModel;
import com.boss.analyticsacademy.model.SubcategoriaModel;
import com.boss.analyticsacademy.adapter.CategoriaSpinnerAdapter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.ArrayList;
import java.util.List;

import dmax.dialog.SpotsDialog;


public class CadastrarSubcategoriasActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private Button btnPupliSubcCategoria;
    private ImageView imgSubcategoria;
    private EditText editTituloSubcategoria;
    private SubcategoriaModel subcategoria = new SubcategoriaModel(); // Alterado para SubcategoriaModel
    private CategoriaModel categoriaSelecionada; // Para guardar a categoria selecionada no spinner
    private List<String> listaFotosSubcategoriasRecuperadas = new ArrayList<>();
    private android.app.AlertDialog dialog;
    private StorageReference storage;
    private List<String> listaURLFotos = new ArrayList<>();
    private Spinner spinnerCategoria;
    private List<CategoriaModel> listaCategorias = new ArrayList<>();
    private DatabaseReference categoriasRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cadastrar_subcategorias);
        storage = ConfiguracaoFirebase.getStorage();

        inicializacao();

        configuracao_navegationbar_statusbar();

        configurando_acoes_click();

        configurarSpinner();

    }

    private void configurarSpinner() {
        categoriasRef = ConfiguracaoFirebase.getFirebaseDatabase().child("categorias");

        categoriasRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaCategorias.clear();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    CategoriaModel categoria = ds.getValue(CategoriaModel.class);
                    if (categoria != null) {
                        listaCategorias.add(categoria);
                    }
                }
                // Criar e configurar o adaptador
                CategoriaSpinnerAdapter adapter = new CategoriaSpinnerAdapter(CadastrarSubcategoriasActivity.this, listaCategorias);
                spinnerCategoria.setAdapter(adapter);

                spinnerCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        categoriaSelecionada = (CategoriaModel) parent.getItemAtPosition(position);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        categoriaSelecionada = null;
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CadastrarSubcategoriasActivity.this, "Erro ao carregar categorias: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void configurando_acoes_click() {
        imgSubcategoria.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                escolherImagem(1);
            }
        });

        btnPupliSubcCategoria.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                validarDadosSubcategoria(); // Alterado o nome do método
            }
        });
    }
    public void escolherImagem(int requestCode){
        Intent i = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(i,requestCode);
    }

    public void validarDadosSubcategoria(){ // Alterado o nome do método
        if (categoriaSelecionada == null) {
            exibirMensagemErro("Selecione uma categoria principal.");
            return;
        }

        String tituloSubcategoria = editTituloSubcategoria.getText().toString();

        if (!listaFotosSubcategoriasRecuperadas.isEmpty()) {
            if (!tituloSubcategoria.isEmpty()) {
                subcategoria.setTitulo(tituloSubcategoria);
                subcategoria.setIdCategoria(categoriaSelecionada.getIdCategoria());
                // O campo 'ativo' não está no SubcategoriaModel fornecido, se existir, adicione aqui
                // subcategoria.setAtivo(switchCategoria.isChecked());
                salvarSubcategoria(); // Alterado o nome do método
            } else { exibirMensagemErro("Preencha o campo título da subcategoria"); }
        } else { exibirMensagemErro("Selecione ao menos uma imagem para a subcategoria."); }
    }

    public void exibirMensagemErro(String mensagem){
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }

    public void salvarSubcategoria(){ // Alterado o nome do método
        dialog = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Salvando nova subcategoria")
                .setCancelable(false)
                .build();
        dialog.show();

        for (int i = 0; i < listaFotosSubcategoriasRecuperadas.size(); i++){
            String urlImagem = listaFotosSubcategoriasRecuperadas.get(i);
            int tamanhoLista = listaFotosSubcategoriasRecuperadas.size();
            salvarFotoStorageSubcategoria(urlImagem, tamanhoLista, i+1); // Alterado o nome do método
        }
    }
    private void salvarFotoStorageSubcategoria(String urlString, int totalFotos, int contador) { // Alterado o nome do método

        // Caminho da imagem: imagens/categorias/categoriaId/imagemX.jpeg
        StorageReference imagemRef = storage.child("imagens")
                .child("categorias")
                .child(subcategoria.getIdCategoria()) // Usar o ID da categoria selecionada
                .child(subcategoria.getIdSubcategoria())
                .child("imagem" + contador + ".jpeg");

        UploadTask uploadTask = imagemRef.putFile(Uri.parse(urlString));

        uploadTask.addOnSuccessListener(taskSnapshot ->
                imagemRef.getDownloadUrl().addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String urlConvertida = task.getResult().toString();
                        listaURLFotos.add(urlConvertida);

                        if (totalFotos == listaURLFotos.size()) {
                            subcategoria.setFotos(listaURLFotos);

                            subcategoria.salvar(); // Salvar o objeto SubcategoriaModel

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

            imgSubcategoria.setImageURI(imagemSelecionada);
            listaFotosSubcategoriasRecuperadas.add(caminhoImagem);
        }
    }
    private void inicializacao() {
        toolbar = findViewById(R.id.toolbar9);
        btnPupliSubcCategoria = findViewById(R.id.btnPupliCategoria);
        imgSubcategoria = findViewById(R.id.imgCategoria);
        editTituloSubcategoria = findViewById(R.id.editTituloCategoria);
        // switchCategoria = findViewById(R.id.switchCategoria); // Removido se não for usado para subcategoria
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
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