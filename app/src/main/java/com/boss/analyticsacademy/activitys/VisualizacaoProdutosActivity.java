package com.boss.analyticsacademy.activitys;

import static android.view.View.INVISIBLE;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.AnuncioMeuCarrinhoModel;
import com.boss.analyticsacademy.model.AnuncioModel;
import com.denzcoskun.imageslider.ImageSlider;
import com.denzcoskun.imageslider.constants.ScaleTypes;
import com.denzcoskun.imageslider.models.SlideModel;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.List;

import dmax.dialog.SpotsDialog;

public class VisualizacaoProdutosActivity extends AppCompatActivity {

    private Button btnAddCarrinho, btnChat, btnCompra;
    private String nome;
    private String descricao;
    private String categoria;
    private String estado;
    private double preco;
    private int estoque;
    private String marca;
    private String urlFotos;
    private int imagen;
    private String sku;
    private double peso;
    private AnuncioModel.Dimensoes dimensoes;
    private boolean ativo;
    private String dataCriacao;
    private String dataAtualizacao;

    private TextView txtAvaliacao, txtNomeProduto, txtPrecoVisualizacao;
    private DatabaseReference anuncioRef;
    private DatabaseReference carrinhoRef;
    private List<SlideModel> imageList = new ArrayList<>(); // Create image list

    private android.app.AlertDialog dialog;
    private AnuncioMeuCarrinhoModel meuCarrinhoModel;

    private AnuncioModel anuncio;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        anuncio = (AnuncioModel) getIntent().getSerializableExtra("anuncio");

        setContentView(R.layout.activity_visualizacao_produtos);
        inicializar();
        configuracao_navegationbar_statusbar();
        recuperandoInformacoes();
        configurando_botoes();

    }

    private void configurando_botoes() {

        btnAddCarrinho.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                adicionandoProdutoNoCarrinho();
                Toast.makeText(
                        getApplicationContext(),
                        "Produto adicionado ao carrinho",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    private void adicionandoProdutoNoCarrinho() {
        AnuncioMeuCarrinhoModel item = new AnuncioMeuCarrinhoModel();

        item.setIdAnuncio(anuncio.getIdAnuncio());
        item.setTitulo(anuncio.getTitulo());
        item.setValorString(anuncio.getValorString());
        item.setValorCentavos(anuncio.getValorCentavos());
        item.setCheckedCarrinho(true);

        if (anuncio.getFotos() != null && !anuncio.getFotos().isEmpty()) {
            item.setUrlImage(anuncio.getFotos().get(0));
        }

        item.setEstado(anuncio.getEstado());
        item.setCategoria(anuncio.getCategoria());
        item.setTotalItem(1);
        item.setContrato("Contrato1");

        // ✅ FECHA O DIALOG SOMENTE QUANDO O FIREBASE TERMINAR
        item.salvar();
    }



    private void recuperandoInformacoes() {

        anuncioRef = ConfiguracaoFirebase.getFirebaseDatabase().child("anuncios")
                .child(anuncio.getEstado())
                .child(anuncio.getCategoria())
                .child(anuncio.getIdAnuncio());

        anuncioRef.addValueEventListener(new ValueEventListener() {

            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                AnuncioModel anuncio = snapshot.getValue(AnuncioModel.class);

                if (anuncio == null) return;

                // Nome e preço (caso queira garantir)
                txtNomeProduto.setText(anuncio.getTitulo());
                txtPrecoVisualizacao.setText(String.valueOf(anuncio.getValorString()));


                txtAvaliacao.setVisibility(View.VISIBLE);
                txtAvaliacao.setText(Double.toString(anuncio.getAvaliacao()));
                if (anuncio.getAvaliacao() < 2.4) txtAvaliacao.setVisibility(View.GONE);


                // SLIDER DE IMAGENS
                imageList.clear();

                if (anuncio.getFotos() != null) {
                    for (String url : anuncio.getFotos()) {
                        imageList.add(new SlideModel(url, ScaleTypes.FIT));
                    }
                }

                ImageSlider imageSlider = findViewById(R.id.sliderProdutos);
                imageSlider.setImageList(imageList);
                //imageSlider.setsceType;
            }


            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }
    private void configuracao_navegationbar_statusbar() {
        getWindow().setStatusBarColor(
                ContextCompat.getColor(this, R.color.azul)
        );

        getWindow().setNavigationBarColor(
                ContextCompat.getColor(this, R.color.gray)
        );
    }
    private void inicializar() {
        btnChat = findViewById(R.id.btnChat);
        btnChat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), ChatActivity.class);
                startActivity(intent);
            }
        });
        btnCompra = findViewById(R.id.btnCompra);
        btnAddCarrinho = findViewById(R.id.btnAddCarrinho);
        txtNomeProduto = findViewById(R.id.txtNomeProdutoVisualizacao);
        txtPrecoVisualizacao = findViewById(R.id.txtPrecoVisualizacao);
        txtAvaliacao = findViewById(R.id.txtAvaliacao);
    }
    @Override
    protected void onDestroy() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
        super.onDestroy();
    }
}