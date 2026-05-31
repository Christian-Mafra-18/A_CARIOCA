package com.boss.analyticsacademy.activitys;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterConversas;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.ConversationModel;
import com.boss.analyticsacademy.model.UsuarioModel;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.MarkerView;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.github.mikephil.charting.utils.MPPointF;

public class AreaVendasActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private Button btn_meus_anuncios, btn_anunciar, btn_banners, btn_meus_banners, btn_minhas_categorias, btn_subcategorias,btn_categorias, btn_mensagens, btn_minhas_subcategorias;
    private View mainLayout;
    private RecyclerView recyclerMensagens;
    private AdapterConversas adapter;
//    private DatabaseReference usuarioRef;
    private DatabaseReference conversasRef;
    private ArrayList<ConversationModel> listaContatos;
    private ValueEventListener valueEventListenerContatos;
    private Drawable drawable;
    private TextView txtVerMaisMensagens;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_area_vendas);

        inicializacao();
        configuracao_navegationbar_statusbar();
        configurandoJanela();

        configurando_acoes_click();
        configurandoRecyclerMensagens();

        configurandoGrafico();
    }

    private void configurandoGrafico() {

        LineChart chart = findViewById(R.id.lineChart);

        List<Entry> entries = new ArrayList<>();
        entries.add(new Entry(0, 1200));  // Jan
        entries.add(new Entry(1, 900));   // Fev
        entries.add(new Entry(2, 1800));  // Mar
        entries.add(new Entry(3, 2200));  // Abr
        entries.add(new Entry(4, 1700));  // Mai
        entries.add(new Entry(5, 2500));  // Jun
        entries.add(new Entry(6, 3000));  // Jul
        entries.add(new Entry(7, 2800));  // Ago
        entries.add(new Entry(8, 3200));  // Set
        entries.add(new Entry(9, 3500));  // Out
        entries.add(new Entry(10, 4000)); // Nov
        entries.add(new Entry(11, 4500)); // Dez

        LineDataSet dataSet = new LineDataSet(entries, "Repasses (R$)");

        // 🎯 Estilo da linha
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setColor(ContextCompat.getColor(this, R.color.azul_intenco));
        dataSet.setLineWidth(1.5f);
        dataSet.setCubicIntensity(0.2f);

        // 🎯 Pontos
        dataSet.setCircleColor(ContextCompat.getColor(this, R.color.azul_intenco));
        dataSet.setCircleRadius(4f);
        dataSet.setDrawCircleHole(true);
        dataSet.setCircleHoleColor(Color.WHITE);

        //Remover valores nos pontos
        dataSet.setDrawValues(false);

        // 🎯 Preenchimento (degradê)
        dataSet.setDrawFilled(true);
        Drawable drawable = ContextCompat.getDrawable(this, R.drawable.gradient_chart);
        dataSet.setFillDrawable(drawable);

        // 🎯 Interação
        dataSet.setHighlightEnabled(true);
        dataSet.setDrawHighlightIndicators(true);
        dataSet.setHighLightColor(Color.LTGRAY);
        dataSet.setHighlightLineWidth(1f);

        LineData lineData = new LineData(dataSet);
        chart.setData(lineData);

        // 🧼 Limpeza visual
        chart.getDescription().setEnabled(false);
        chart.getLegend().setEnabled(false);
        chart.getAxisRight().setEnabled(false);

        chart.setPadding(0,0,0,20);
        chart.setElevation(8);

        YAxis yAxis = chart.getAxisLeft();
        yAxis.setDrawGridLines(false);
        yAxis.setAxisLineColor(Color.TRANSPARENT);
        yAxis.setDrawZeroLine(true);
        yAxis.setZeroLineColor(Color.LTGRAY);

        // 📅 Eixo X
        final String[] meses = {"Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"};

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(meses));

        //Eixo Y
        yAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {

                if (value >= 1000) {
                    float v = value / 1000f;

                    if (v % 1 == 0) {
                        return (int) v + "k";
                    } else {
                        return String.format(Locale.getDefault(), "%.1fk", v);
                    }
                }

                return String.valueOf((int) value);
            }
        });

        // 💎 Espaçamento lateral (melhora MUITO o visual)
//        chart.setExtraLeftOffset(0f);
//        chart.setExtraRightOffset(0f);
        chart.setMinOffset(4f);

        // 💎 Espaçamento vertical (melhora MUITO o visual)
        chart.setExtraTopOffset(35f);
        chart.setExtraBottomOffset(16f);

        // 🎬 Animação
        chart.animateX(1200);

        //
        MeuMarkerView marker = new MeuMarkerView(this, entries);
        chart.setMarker(marker);

        // 🔢 Cálculo seguro de crescimento
        float ultimo = entries.get(entries.size() - 1).getY();
        float anterior = entries.get(entries.size() - 2).getY();

        float crescimento = 0;
        if (anterior != 0) {
            crescimento = ((ultimo - anterior) / anterior) * 100f;
        }

        // 🎯 Texto inteligente
        TextView txtCrescimento = findViewById(R.id.txtCrescimento);

        String textoCrescimento;


        if (crescimento > 0) {
            textoCrescimento = String.format(Locale.getDefault(), "+%.1f%%", crescimento);

            drawable = ContextCompat.getDrawable(this, R.drawable.outline_arrow_upward_alt_24);
            if (drawable != null) {
                drawable.setTint(ContextCompat.getColor(this, R.color.green));
            }


            txtCrescimento.setTextColor(ContextCompat.getColor(this, R.color.green)); // cor do texto
        } else if (crescimento < 0) {
            textoCrescimento = String.format(Locale.getDefault(), "%.1f%%", crescimento);

            drawable = ContextCompat.getDrawable(this, R.drawable.outline_arrow_downward_alt_24);
            if (drawable != null) {
                drawable.setTint(ContextCompat.getColor(this, R.color.red));
            }

            txtCrescimento.setTextColor(ContextCompat.getColor(this, R.color.red));

        } else {
            textoCrescimento = "0%";
            txtCrescimento.setTextColor(Color.GRAY);
        }

        // aplica o drawable corretamente
        if (drawable != null) {
            txtCrescimento.setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null);
        } else {
            txtCrescimento.setCompoundDrawables(null, null, null, null);
        }
        // espaçamento entre ícone e texto
        txtCrescimento.setCompoundDrawablePadding(8);

        txtCrescimento.setText(textoCrescimento);

        //🔧 Destacar último ponto automaticamente
        chart.highlightValue(entries.size() - 1, 0);

        chart.invalidate();
    }
    private void configurandoRecyclerMensagens() {

        listaContatos = new ArrayList<>();

        adapter = new AdapterConversas(
                listaContatos,
                this
        );

        LinearLayoutManager layoutManager =
                new LinearLayoutManager(this);

        recyclerMensagens.setLayoutManager(layoutManager);

        recyclerMensagens.setHasFixedSize(true);

        recyclerMensagens.setAdapter(adapter);

        recuperarListaContato();
    }
    private void recuperarListaContato() {

        String usuarioLogadoId = ConfiguracaoFirebase.getIdUsuario();

        if (usuarioLogadoId == null) return;

        DatabaseReference userConversationsRef = ConfiguracaoFirebase
                .getFirebaseDatabase()
                .child("userConversations")
                .child(usuarioLogadoId);

        conversasRef = ConfiguracaoFirebase
                .getFirebaseDatabase()
                .child("conversations");

        valueEventListenerContatos =
                userConversationsRef.addValueEventListener(
                        new ValueEventListener() {

                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {

                                listaContatos.clear();

                                if (!snapshot.exists()) {

                                    adapter.notifyDataSetChanged();
                                    return;
                                }

                                for (DataSnapshot dados : snapshot.getChildren()) {

                                    String conversationId = dados.getKey();

                                    if (conversationId != null) {

                                        conversasRef.child(conversationId)
                                                .addListenerForSingleValueEvent(
                                                        new ValueEventListener() {

                                                            @Override
                                                            public void onDataChange(
                                                                    @NonNull DataSnapshot snapshotConversa
                                                            ) {

                                                                ConversationModel conversa =
                                                                        snapshotConversa.getValue(
                                                                                ConversationModel.class
                                                                        );

                                                                if (conversa != null) {

                                                                    listaContatos.add(conversa);

                                                                    listaContatos.sort(
                                                                            (c1, c2) ->
                                                                                    Long.compare(
                                                                                            c2.getLastMessageAt(),
                                                                                            c1.getLastMessageAt()
                                                                                    )
                                                                    );

                                                                    adapter.notifyDataSetChanged();
                                                                }
                                                            }

                                                            @Override
                                                            public void onCancelled(
                                                                    @NonNull DatabaseError error
                                                            ) {

                                                            }
                                                        });
                                    }
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {

                            }
                        });
    }
    private void configurando_acoes_click() {

        txtVerMaisMensagens.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                abrirMensagens();
            }
        });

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

        btn_meus_banners.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), MeusBannersActivity.class);
                startActivity(intent);
            }
        });

        btn_banners.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), CadastrarBannersActivity.class);
                startActivity(intent);
            }
        });
        btn_minhas_categorias.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), MinhasCategoriasActivity.class);
                startActivity(intent);
            }
        });

        btn_categorias.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), CadastrarCategoriasActivity.class);
                startActivity(intent);
            }
        });

        btn_mensagens.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                abrirMensagens();
            }
        });

        btn_minhas_subcategorias.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), MinhasSubcategoriasActivity.class);
                startActivity(intent);
            }
        });

        btn_subcategorias.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), CadastrarSubcategoriasActivity.class);
                startActivity(intent);
            }
        });
    }

    private void abrirMensagens() {
        Intent intent = new Intent(getApplicationContext(), FragmentsActivity.class);
        intent.putExtra("fragments",8);
        startActivity(intent);
    }

    private void configuracao_navegationbar_statusbar() {
        // Configura a cor da Status Bar e Navigation Bar para versões antigas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.azul2));
            window.setNavigationBarColor(ContextCompat.getColor(this, R.color.cinza_nav_bar));
        }

        setSupportActionBar(toolbar);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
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
            // Ajusta o padding da constraintLayout principal para não ficar sob a NavigationBar
            mainLayout.setPadding(
                    mainLayout.getPaddingLeft(),
                    mainLayout.getPaddingTop(),
                    mainLayout.getPaddingRight(),
                    systemBarsInsets.bottom
            );

            return insets;
        });
    }
    private void inicializacao(){
        toolbar = findViewById(R.id.toolbar5);

        btn_meus_anuncios = findViewById(R.id.btn_meus_anuncios);
        btn_anunciar = findViewById(R.id.btn_anunciar);

        btn_meus_banners = findViewById(R.id.btn_meus_banners);
        btn_banners = findViewById(R.id.btn_banners);

        btn_minhas_categorias = findViewById(R.id.btn_minhas_categorias);
        btn_categorias = findViewById(R.id.btn_categorias);

        btn_minhas_subcategorias = findViewById(R.id.btn_minhas_subcategorias);
        btn_subcategorias = findViewById(R.id.btn_subcategorias);

        recyclerMensagens = findViewById(R.id.recyclerMensagens);

        btn_mensagens = findViewById(R.id.btn_mensagens);
        mainLayout = findViewById(R.id.main_chat);

        txtVerMaisMensagens = findViewById(R.id.txtVerMaisMensagens);
    }

    public class MeuMarkerView extends MarkerView {

        private TextView txtValor;
        private TextView txtVariacao;
        private List<Entry> entries;
        private MPPointF offset;

        public MeuMarkerView(Context context, List<Entry> entries) {
            super(context, R.layout.marker_view);
            this.entries = entries;

            txtValor = findViewById(R.id.txtValor);
            txtVariacao = findViewById(R.id.txtVariacao);
        }

        @Override
        public void refreshContent(Entry e, Highlight highlight) {

            if (e == null) return;

            float valorAtual = e.getY();


            String texto = String.format(
                    Locale.getDefault(),
                    "R$ %,.2f",
                    valorAtual
            );

            txtValor.setText(texto);

            // 🔢 índice atual
            int index = (int) e.getX();

            if (index > 0 && index < entries.size()) {

                float valorAnterior = entries.get(index - 1).getY();

                float variacao = 0;
                if (valorAnterior != 0) {
                    variacao = ((valorAtual - valorAnterior) / valorAnterior) * 100f;
                }

                // 🎯 formatação
                txtVariacao.setText(String.format(Locale.getDefault(), "%+.1f%%", variacao));

                // 🎨 cores + ícone
                Drawable drawable;

                if (variacao > 0) {
                    txtVariacao.setTextColor(Color.parseColor("#4CAF50")); // verde
                    drawable = ContextCompat.getDrawable(getContext(), R.drawable.outline_arrow_upward_alt_24);
                } else if (variacao < 0) {
                    txtVariacao.setTextColor(Color.RED);
                    drawable = ContextCompat.getDrawable(getContext(), R.drawable.outline_arrow_downward_alt_24);
                } else {
                    txtVariacao.setTextColor(Color.GRAY);
                    drawable = null;
                }

                if (drawable != null) {
                    drawable.setBounds(0, 0, 40, 40);
                    txtVariacao.setCompoundDrawables(drawable, null, null, null);
                }

            } else {
                // primeiro mês não tem comparação
                txtVariacao.setText("—");
                txtVariacao.setTextColor(Color.GRAY);
            }


            // 📍 posicionamento (o seu que já funciona)
            offset = new MPPointF(-(getWidth() / 2f), -getHeight() - 10);

            if (highlight != null && highlight.getX() >= 10) {
                offset = new MPPointF(-(getWidth()), -getHeight() - 10);
            }

            super.refreshContent(e, highlight);
        }

        @Override
        public MPPointF getOffset() {
            return offset;
        }
    }
}

