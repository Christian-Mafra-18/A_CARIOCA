package com.boss.analyticsacademy.activitys;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.boss.analyticsacademy.R;

public class AreaVendasActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private Button btn_meus_anuncios, btn_anunciar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_area_vendas);

        inicializacao();
        configuracao_navegationbar_statusbar();

        configurando_acoes_click();
    }

    private void configurando_acoes_click() {

        btn_meus_anuncios.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), MeusAnunciosActivity.class);
                startActivity(intent);
            }
        });

        btn_anunciar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), CadastrarAnuncioActivity.class);
                startActivity(intent);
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

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void inicializacao(){
        toolbar = findViewById(R.id.toolbar5);
        btn_meus_anuncios = findViewById(R.id.btn_meus_anuncios);
        btn_anunciar = findViewById(R.id.btn_anunciar);
    }
}