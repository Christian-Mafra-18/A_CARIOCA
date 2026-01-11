package com.boss.analyticsacademy.activitys;

import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.boss.analyticsacademy.R;
import com.boss.analyticsacademy.adapter.AdapterCarrinhoProduto;
import com.boss.analyticsacademy.configFirebase.ConfiguracaoFirebase;
import com.boss.analyticsacademy.model.AnuncioMeuCarrinhoModel;
import com.github.kittinunf.fuel.Fuel;
import com.github.kittinunf.fuel.core.FuelError;
import com.github.kittinunf.fuel.core.Handler;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import dmax.dialog.SpotsDialog;
import kotlin.Pair;

import com.stripe.android.PaymentConfiguration;
import com.stripe.android.paymentsheet.*;

import org.json.JSONException;
import org.json.JSONObject;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;


public class MeuCarrinhoActivity extends AppCompatActivity {

    private ImageView imgPaymentMethod;
    private ConstraintLayout btnAdress, btnPaymentMethod, btnFrete;
    private RecyclerView recyclerView;
    private TextView textTotal, txtTotalOrdem, txtDelivery, txtPaymentMethod, txtEndereco, nome, telefone, cep, estado_cidade, bairro, rua, numero, complemento;
    private Switch switchSalvar;
    private Button btnFinalizar, btnCancelar, btnSalvar;
    private Toolbar toolbar;
    private List<AnuncioMeuCarrinhoModel> anuncios_no_carrinho;
    private AdapterCarrinhoProduto adapter;
    private DatabaseReference meuCarrinhoUsuarioRef, usuarioRef;
    private android.app.AlertDialog dialog;
    private PaymentSheet paymentSheet;
    private String paymentIntentClientSecret, ufJson, cidadeJson, bairroJson, ruaJson;
    private PaymentSheet.CustomerConfiguration customerConfig;
    private long totalOrdemCentavos = 0;
    private BottomSheetDialog bottomSheetDialogAdress;
    private enum PaymentMethod {PIX, CARTAO, BOLETO}

    private PaymentMethod paymentMethodSelecionado = PaymentMethod.PIX; // padrão


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store_carrinho);

        meuCarrinhoUsuarioRef = ConfiguracaoFirebase.getFirebaseDatabase()
                .child("meu_carrinho")
                .child(ConfiguracaoFirebase.getIdUsuario());

        inicializacao();
        configuracao_navegationbar_statusbar();
        configurarRecyclerView();
        atualizarTotal();


        btnFrete.setOnClickListener(v -> {
            mostrar_bottom_dialog_frete_selector();
        });
        btnAdress.setOnClickListener(v -> {
            mostrar_bottom_dialog_adress_choise();
        });

        btnPaymentMethod.setOnClickListener(v -> {
            mostrar_bottom_dialog_payment_method();
        });

        btnFinalizar.setOnClickListener(v -> {
            if (totalOrdemCentavos <= 0) {
                Toast.makeText(this,
                        "Inclua pelo menos um item ao carrinho",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            getDetailsPayment(totalOrdemCentavos);
        });


        paymentSheet = new PaymentSheet.Builder(this::onPaymentSheetResult).build(this);

    }

    // ================================
    // Stripe
    // ================================
    private void getDetailsPayment(long amountCentavos) {

        String url = "https://us-central1-analyticsacademy-53039e0f.cloudfunctions.net/stripePayment";

        List<Pair<String, Object>> params = new ArrayList<>();
        params.add(new Pair<>("amount", amountCentavos));

        Fuel.INSTANCE.post(url, params)
                .responseString(new Handler<String>() {

                    @Override
                    public void success(String response) {
                        try {
                            JSONObject result = new JSONObject(response);

                            paymentIntentClientSecret =
                                    result.getString("paymentIntent");

                            PaymentConfiguration.init(
                                    getApplicationContext(),
                                    result.getString("publishableKey")
                            );

                            runOnUiThread(() -> showStripePaymentSheet());

                        } catch (JSONException e) {
                            runOnUiThread(() ->
                                    Toast.makeText(
                                            MeuCarrinhoActivity.this,
                                            "Erro ao processar pagamento",
                                            Toast.LENGTH_SHORT
                                    ).show()
                            );
                        }
                    }

                    @Override
                    public void failure(@NonNull FuelError fuelError) {
                        runOnUiThread(() ->
                                Toast.makeText(
                                        MeuCarrinhoActivity.this,
                                        "Erro ao criar pagamento",
                                        Toast.LENGTH_SHORT
                                ).show()
                        );
                    }
                });
    }


    private void showStripePaymentSheet(){
        final PaymentSheet.Configuration configuration = new PaymentSheet.Configuration.Builder("Analytics Academy, Inc.")
                .customer(customerConfig)
                .allowsDelayedPaymentMethods(true)
                .build();
        paymentSheet.presentWithPaymentIntent(
                paymentIntentClientSecret,
                configuration
        );
    }
    void onPaymentSheetResult(final PaymentSheetResult paymentSheetResult) {
        if (paymentSheetResult instanceof PaymentSheetResult.Canceled) {
            Toast.makeText(getApplicationContext(), "Pagamento Cancelado", Toast.LENGTH_SHORT).show();
        } else if (paymentSheetResult instanceof PaymentSheetResult.Failed) {
            Toast.makeText(getApplicationContext(), ((PaymentSheetResult.Failed) paymentSheetResult).getError().toString(), Toast.LENGTH_SHORT).show();
        } else if (paymentSheetResult instanceof PaymentSheetResult.Completed) {
            // Display for example, an order confirmation screen
            Toast.makeText(getApplicationContext(), "Pagamento Concluído", Toast.LENGTH_SHORT).show();
        }
    }


    // ================================
    // Configura RecyclerView
    // ================================
    private void configurarRecyclerView() {
        anuncios_no_carrinho = new ArrayList<>();

        adapter = new AdapterCarrinhoProduto(
                anuncios_no_carrinho,
                new AdapterCarrinhoProduto.OnCartItemChangeListener() {

                    @Override
                    public void onItemRemoved(int position) {
                        atualizarTotal();
                    }

                    @Override
                    public void onChanged() {
                        atualizarTotal();
                    }
                });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
        recyclerView.setAdapter(adapter);

        recuperarProdutosFirebase();
    }

    private void recuperarProdutosFirebase() {

        dialog = new SpotsDialog.Builder()
                .setContext(this)
                .setMessage("Recuperando itens do carrinho")
                .setCancelable(false)
                .build();

        dialog.show();

        meuCarrinhoUsuarioRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                anuncios_no_carrinho.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    AnuncioMeuCarrinhoModel item =
                            ds.getValue(AnuncioMeuCarrinhoModel.class);

                    if (item != null) {
                        anuncios_no_carrinho.add(item);
                    }
                }

                Collections.reverse(anuncios_no_carrinho);
                adapter.notifyDataSetChanged();
                atualizarTotal();

                // FECHA O DIALOG AQUI
                if (dialog != null && dialog.isShowing()) {
                    dialog.dismiss();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (dialog != null && dialog.isShowing()) {
                    dialog.dismiss();
                }
            }
        });
    }


    // ================================
    // Atualiza valores do carrinho
    // ================================
    private void atualizarTotal() {

        long totalCentavos = 0;
        long deliveryCentavos = 0;
        long taxasCentavos = 0;

        for (AnuncioMeuCarrinhoModel item : anuncios_no_carrinho) {
            if (item.getCheckedCarrinho()) {
                totalCentavos += item.getValorCentavos() * item.getTotalItem();
            }
        }

        this.totalOrdemCentavos = totalCentavos + deliveryCentavos + taxasCentavos;

        textTotal.setText(formatarMoeda(totalCentavos));
        txtTotalOrdem.setText(formatarMoeda(this.totalOrdemCentavos));
        txtDelivery.setText(
                deliveryCentavos == 0 ? "Frete grátis" : formatarMoeda(deliveryCentavos)
        );
    }


    private String formatarMoeda(long valorCentavos) {
        BigDecimal valor = BigDecimal
                .valueOf(valorCentavos)
                .divide(BigDecimal.valueOf(100));

        return NumberFormat
                .getCurrencyInstance(new Locale("pt", "BR"))
                .format(valor);
    }

    // ==============================
    // Configurando retorno para tela principal
    //===============================
    @Override
    public boolean onSupportNavigateUp() {
        finish(); // volta para a activity anterior
        return true;
    }

    @Override
    protected void onDestroy() {
        if (dialog != null && dialog.isShowing()) {
            dialog.dismiss();
        }
        super.onDestroy();
    }

    // ================================
    // StatusBar e Toolbar
    // ================================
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

    private void mostrar_bottom_dialog_payment_method() {

        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this)
                .inflate(R.layout.fragment_bottom_sheet_dialog_payment_method, null);

        // Radios
        RadioButton radioPix = view.findViewById(R.id.radioPix);
        RadioButton radioCartao = view.findViewById(R.id.radioCartao);
        RadioButton radioBoleto = view.findViewById(R.id.radioBoleto);

        bottomSheetDialog.setContentView(view);

        // Layout pai (ConstraintLayout clicável)
        View layoutPix = (View) radioPix.getParent();
        View layoutCartao = (View) radioCartao.getParent();
        View layoutBoleto = (View) radioBoleto.getParent();

        // =========================
        // RESTAURA SELEÇÃO ANTERIOR
        // =========================
        radioPix.setChecked(false);
        radioCartao.setChecked(false);
        radioBoleto.setChecked(false);

        switch (paymentMethodSelecionado) {
            case PIX:
                radioPix.setChecked(true);
                break;
            case CARTAO:
                radioCartao.setChecked(true);
                break;
            case BOLETO:
                radioBoleto.setChecked(true);
                break;
        }

        // Listener único
        View.OnClickListener clickListener = v -> {

            radioPix.setChecked(false);
            radioCartao.setChecked(false);
            radioBoleto.setChecked(false);

            if (v == layoutPix || v == radioPix) {
                radioPix.setChecked(true);
                paymentMethodSelecionado = PaymentMethod.PIX;
                imgPaymentMethod.setImageResource(R.drawable.icons8_pix_20);
                txtPaymentMethod.setText("PIX");

            } else if (v == layoutCartao || v == radioCartao) {
                radioCartao.setChecked(true);
                paymentMethodSelecionado = PaymentMethod.CARTAO;
                imgPaymentMethod.setImageResource(R.drawable.credit_card);
                txtPaymentMethod.setText("Cartão de crédito");

            } else if (v == layoutBoleto || v == radioBoleto) {
                radioBoleto.setChecked(true);
                paymentMethodSelecionado = PaymentMethod.BOLETO;
                imgPaymentMethod.setImageResource(R.drawable.icons8_boleto_24);
                txtPaymentMethod.setText("Boleto");
            }

            bottomSheetDialog.dismiss();
        };

        // Clique no layout
        layoutPix.setOnClickListener(clickListener);
        layoutCartao.setOnClickListener(clickListener);
        layoutBoleto.setOnClickListener(clickListener);

        // Clique direto no radio
        radioPix.setOnClickListener(clickListener);
        radioCartao.setOnClickListener(clickListener);
        radioBoleto.setOnClickListener(clickListener);

        // === CONFIGURAÇÃO DE ALTURA ===
        View bottomSheetInternal =
                bottomSheetDialog.getDelegate()
                        .findViewById(com.google.android.material.R.id.design_bottom_sheet);

        if (bottomSheetInternal != null) {
            BottomSheetBehavior<View> behavior =
                    BottomSheetBehavior.from(bottomSheetInternal);

            DisplayMetrics displayMetrics = new DisplayMetrics();
            getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);

            int screenHeight = displayMetrics.heightPixels;

            ViewGroup.LayoutParams layoutParams =
                    bottomSheetInternal.getLayoutParams();
            layoutParams.height = (int) (screenHeight * 0.35f);
            bottomSheetInternal.setLayoutParams(layoutParams);

            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }

        bottomSheetDialog.show();
    }




    private void mostrar_bottom_dialog_frete_selector() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.fragment_bottom_sheet_dialog_frete_selector, null);
        bottomSheetDialog.setContentView(view);

        View bottomSheetInternal = bottomSheetDialog.getDelegate().findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheetInternal != null) {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheetInternal);

            DisplayMetrics displayMetrics = new DisplayMetrics();
            this.getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
            int screenHeight = displayMetrics.heightPixels;

            ViewGroup.LayoutParams layoutParams = bottomSheetInternal.getLayoutParams();
            layoutParams.height = (int) (screenHeight * 8.5 / 10.0);
            bottomSheetInternal.setLayoutParams(layoutParams);

            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        } else {
            this.getWindow().setNavigationBarColor(ContextCompat.getColor(this.getApplicationContext(), R.color.escuro_nav_bar));
        }
        bottomSheetDialog.show();
    }

    private void mostrar_bottom_dialog_adress_choise() {

        bottomSheetDialogAdress = new BottomSheetDialog(MeuCarrinhoActivity.this);

        View view = LayoutInflater.from(this)
                .inflate(R.layout.fragment_bottom_sheet_dialog_adress_choise, null);

        // 🔹 setContentView PRIMEIRO
        bottomSheetDialogAdress.setContentView(view);

        // 🔹 Depois faz os findViewById
        nome = view.findViewById(R.id.txtNome);
        telefone = view.findViewById(R.id.txtTelefone);
        cep = view.findViewById(R.id.txtCEP);
        cep.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() == 9) { // #####-###
                    buscarCep(s.toString().replace("-", ""));
                }
            }
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        estado_cidade = view.findViewById(R.id.txtEstadoCidade);
        bairro = view.findViewById(R.id.txtBairro);
        rua = view.findViewById(R.id.txtNomeRua);
        numero = view.findViewById(R.id.txtNumero);
        complemento = view.findViewById(R.id.txtComplemento);
        switchSalvar = view.findViewById(R.id.switchSalvarEndereço);
        btnSalvar = view.findViewById(R.id.btnSalvar);
        btnCancelar = view.findViewById(R.id.btnCancelar);

        btnSalvar.setOnClickListener(v -> validarEndereco());

        btnCancelar.setOnClickListener(v -> bottomSheetDialogAdress.dismiss());

        // 🔹 Agora sim o BottomSheet existe internamente
        View bottomSheetInternal = bottomSheetDialogAdress
                .findViewById(com.google.android.material.R.id.design_bottom_sheet);

        if (bottomSheetInternal != null) {
            BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheetInternal);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }

        bottomSheetDialogAdress.show();
    }

    private void validarEndereco() {
        if (!nome.getText().isEmpty()) {
            if (!telefone.getText().isEmpty() && telefone.getText().length() == 15) {
                if (!cep.getText().isEmpty()) { //ValidarCEP
                    if (!estado_cidade.getText().isEmpty()) {
                        if (!bairro.getText().isEmpty()) {
                            if (!rua.getText().isEmpty()) {
                                if (!numero.getText().isEmpty()) {

                                    txtEndereco.setText(ruaJson + "; " + numero.getText().toString() + "; " + bairroJson);
                                    bottomSheetDialogAdress.cancel();
                                } else {
                                    numero.setError("Campo obrigatório");
                                }
                            } else {
                                rua.setError("Campo obrigatório");
                            }
                        } else {
                            bairro.setError("Campo obrigatório");
                        }
                    } else {
                        estado_cidade.setError("Campo obrigatório");
                    }
                } else {
                    cep.setError("Campo obrigatório");
                }
            } else {
                telefone.setError("Campo obrigatório");
            }
        } else {
            nome.setError("Campo obrigatório");
        }
    }

    private void buscarCep(String cepDigitado) {

        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url("https://viacep.com.br/ws/" + cepDigitado + "/json/")
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() ->
                        cep.setError("Erro ao buscar CEP")
                );
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                if (!response.isSuccessful()) return;

                try {
                    JSONObject json = new JSONObject(response.body().string());

                    ufJson = json.getString("uf");
                    cidadeJson = json.getString("localidade");
                    bairroJson = json.getString("bairro");
                    ruaJson = json.getString("logradouro");

                    runOnUiThread(() -> {
                        estado_cidade.setText(ufJson + " - " + cidadeJson);
                        bairro.setText(bairroJson);
                        rua.setText(ruaJson);
                    });

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    // ================================
    // Inicialização dos componentes
    // ================================
    private void inicializacao() {
        recyclerView = findViewById(R.id.recyclerCarrinho);
        textTotal = findViewById(R.id.textTotal);
        txtTotalOrdem = findViewById(R.id.txtTotalOrdem);
        btnFinalizar = findViewById(R.id.btnSalvar);
        toolbar = findViewById(R.id.toolbar4);
        txtDelivery = findViewById(R.id.txtDelivery);
        txtDelivery = findViewById(R.id.txtDelivery);
        btnPaymentMethod = findViewById(R.id.btnPaymentMethod);
        btnAdress  = findViewById(R.id.btnAdress);
        btnFrete  = findViewById(R.id.btnFrete);
        txtPaymentMethod  = findViewById(R.id.txtPaymentMethod);
        imgPaymentMethod  = findViewById(R.id.imgPaymentMethod);
        txtEndereco  = findViewById(R.id.txtEndereco);

    }
}
